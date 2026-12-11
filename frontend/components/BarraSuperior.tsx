"use client";

import { FormEvent, useCallback, useEffect, useRef, useState } from "react";
import Link from "next/link";
import styles from "./BarraSuperior.module.css";

type Contacto = { id: number; usuario: string; mensajesNoLeidos: number };
type Mensaje = { id: number; emisor: string; receptor: string; contenido: string; fechaHora: string };
type RespuestaApi = { usuario?: string; mensaje?: string; message?: string; detalles?: string[] };
type PanelActivo = "perfil" | "chat" | null;

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

async function mensajeDeError(respuesta: Response, alternativo: string) {
  try {
    const cuerpo = await respuesta.json() as RespuestaApi;
    return cuerpo.detalles?.join(" ") || cuerpo.mensaje || cuerpo.message || alternativo;
  } catch {
    return alternativo;
  }
}

export default function BarraSuperior({ pagina, mostrarCandidatos = false }: { pagina: string; mostrarCandidatos?: boolean }) {
  const [panelActivo, setPanelActivo] = useState<PanelActivo>(null);
  const [usuario, setUsuario] = useState<string | null>(null);
  const [contactos, setContactos] = useState<Contacto[]>([]);
  const [contactoId, setContactoId] = useState<number | null>(null);
  const [mensajes, setMensajes] = useState<Mensaje[]>([]);
  const [errorSesion, setErrorSesion] = useState<string | null>(null);
  const [errorChat, setErrorChat] = useState<string | null>(null);
  const [cargandoSesion, setCargandoSesion] = useState(true);
  const [cargandoMensajes, setCargandoMensajes] = useState(false);
  const [enviando, setEnviando] = useState(false);
  const [nombreUsuario, setNombreUsuario] = useState("");
  const [contrasenia, setContrasenia] = useState("");
  const [contenido, setContenido] = useState("");
  const finMensajesRef = useRef<HTMLDivElement>(null);

  const cargarSesion = useCallback(async () => {
    try {
      const respuesta = await fetch(`${API_URL}/api/auth/yo`, { credentials: "include" });
      if (respuesta.status === 401) {
        setUsuario(null);
        return;
      }
      if (!respuesta.ok) throw new Error(await mensajeDeError(respuesta, "No se pudo consultar la sesión."));
      const cuerpo = await respuesta.json() as RespuestaApi;
      if (!cuerpo.usuario) throw new Error("La API no informó el usuario autenticado.");
      setUsuario(cuerpo.usuario);
      setErrorSesion(null);
    } catch (e) {
      setUsuario(null);
      setErrorSesion(e instanceof Error ? e.message : "No se pudo consultar la sesión.");
    } finally {
      setCargandoSesion(false);
    }
  }, []);

  const cargarContactos = useCallback(async () => {
    if (!usuario) return;
    try {
      const respuesta = await fetch(`${API_URL}/api/chat/contactos`, { credentials: "include" });
      if (respuesta.status === 401) {
        setUsuario(null);
        throw new Error("La sesión expiró. Iniciá sesión nuevamente desde Mi perfil.");
      }
      if (!respuesta.ok) throw new Error(await mensajeDeError(respuesta, "No se pudieron cargar los miembros de la empresa."));
      const lista = await respuesta.json() as Contacto[];
      setContactos(lista);
      setErrorChat(null);
      return lista;
    } catch (e) {
      setErrorChat(e instanceof Error ? e.message : "No se pudieron cargar los miembros de la empresa.");
      return undefined;
    }
  }, [usuario]);

  const idContactoActual = contactos.some((contacto) => contacto.id === contactoId)
    ? contactoId
    : contactos[0]?.id ?? null;

  const cargarMensajes = useCallback(async () => {
    if (!usuario || idContactoActual === null) return;
    setCargandoMensajes(true);
    try {
      const respuesta = await fetch(`${API_URL}/api/chat/conversaciones/${idContactoActual}/mensajes`, { credentials: "include" });
      if (respuesta.status === 401) {
        setUsuario(null);
        throw new Error("La sesión expiró. Iniciá sesión nuevamente desde Mi perfil.");
      }
      if (!respuesta.ok) throw new Error(await mensajeDeError(respuesta, "No se pudo cargar la conversación."));
      setMensajes(await respuesta.json() as Mensaje[]);
      setErrorChat(null);
      void cargarContactos();
    } catch (e) {
      setErrorChat(e instanceof Error ? e.message : "No se pudo cargar la conversación.");
    } finally {
      setCargandoMensajes(false);
    }
  }, [cargarContactos, idContactoActual, usuario]);

  useEffect(() => {
    // El estado se actualiza al resolverse el fetch; la regla no infiere esa frontera asíncrona.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    void cargarSesion();
  }, [cargarSesion]);

  useEffect(() => {
    if (!usuario) return;
    // El estado se actualiza al resolverse el fetch; la regla no infiere esa frontera asíncrona.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    void cargarContactos();
    const intervalo = window.setInterval(() => { void cargarContactos(); }, 10000);
    return () => window.clearInterval(intervalo);
  }, [cargarContactos, usuario]);

  useEffect(() => {
    if (panelActivo !== "chat" || !usuario || idContactoActual === null) return;
    // El estado se actualiza al resolverse el fetch; la regla no infiere esa frontera asíncrona.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    void cargarMensajes();
    const intervalo = window.setInterval(() => { void cargarMensajes(); }, 5000);
    return () => window.clearInterval(intervalo);
  }, [cargarMensajes, idContactoActual, panelActivo, usuario]);

  useEffect(() => {
    finMensajesRef.current?.scrollIntoView({ behavior: "smooth", block: "end" });
  }, [mensajes]);

  useEffect(() => {
    if (!panelActivo) return;
    function cerrarConEscape(event: KeyboardEvent) {
      if (event.key === "Escape") setPanelActivo(null);
    }
    window.addEventListener("keydown", cerrarConEscape);
    return () => window.removeEventListener("keydown", cerrarConEscape);
  }, [panelActivo]);

  async function iniciarSesion(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setErrorSesion(null);
    try {
      const respuesta = await fetch(`${API_URL}/api/auth/login`, {
        method: "POST",
        credentials: "include",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ usuario: nombreUsuario.trim(), contrasenia }),
      });
      if (!respuesta.ok) throw new Error(await mensajeDeError(respuesta, "Usuario o contraseña incorrectos."));
      const cuerpo = await respuesta.json() as RespuestaApi;
      if (!cuerpo.usuario) throw new Error("La API no informó el usuario autenticado.");
      setUsuario(cuerpo.usuario);
      setNombreUsuario("");
      setContrasenia("");
      setErrorSesion(null);
    } catch (e) {
      setErrorSesion(e instanceof Error ? e.message : "No se pudo iniciar sesión.");
    }
  }

  async function enviarMensaje(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (idContactoActual === null || !contenido.trim()) return;
    setEnviando(true);
    setErrorChat(null);
    try {
      const respuesta = await fetch(`${API_URL}/api/chat/conversaciones/${idContactoActual}/mensajes`, {
        method: "POST",
        credentials: "include",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ contenido: contenido.trim() }),
      });
      if (respuesta.status === 401) {
        setUsuario(null);
        throw new Error("La sesión expiró. Iniciá sesión nuevamente desde Mi perfil.");
      }
      if (!respuesta.ok) throw new Error(await mensajeDeError(respuesta, "No se pudo enviar el mensaje."));
      const mensaje = await respuesta.json() as Mensaje;
      setMensajes((actuales) => [...actuales, mensaje]);
      setContenido("");
      void cargarContactos();
    } catch (e) {
      setErrorChat(e instanceof Error ? e.message : "No se pudo enviar el mensaje.");
    } finally {
      setEnviando(false);
    }
  }

  const totalNoLeidos = contactos.reduce((total, contacto) => total + contacto.mensajesNoLeidos, 0);
  const contactoActual = contactos.find((contacto) => contacto.id === idContactoActual);

  return (
    <header className={styles.topbar}>
      <span className={styles.breadcrumb}><Link className={styles.homeLink} href="/">Capital Humano</Link> <span>/</span> {pagina}</span>
      <div className={styles.actions}>
        {mostrarCandidatos && <Link className={styles.navLink} href="/candidatos">Candidatos</Link>}
        <button
          className={`${styles.actionButton} ${styles.profileButton}`}
          type="button"
          aria-expanded={panelActivo === "perfil"}
          aria-haspopup="dialog"
          onClick={() => setPanelActivo((actual) => actual === "perfil" ? null : "perfil")}
        >
          <span className={styles.avatar} aria-hidden="true">{usuario?.slice(0, 1).toUpperCase() ?? "?"}</span>
          <span>{cargandoSesion ? "Cargando…" : usuario ?? "Mi perfil"}</span>
        </button>
        <button
          className={styles.actionButton}
          type="button"
          aria-label={`Chat global y notificaciones${totalNoLeidos ? `, ${totalNoLeidos} mensajes sin leer` : ""}`}
          aria-expanded={panelActivo === "chat"}
          aria-haspopup="dialog"
          onClick={() => setPanelActivo((actual) => actual === "chat" ? null : "chat")}
        >
          <span className={styles.chatIcon} aria-hidden="true">✉</span>
          <span className={styles.chatLabel}>Mensajes</span>
          {totalNoLeidos > 0 && <span className={styles.unreadBadge}>{totalNoLeidos > 99 ? "99+" : totalNoLeidos}</span>}
        </button>
        <Link href="/salir" className={styles.logout}>Salir</Link>
      </div>

      {panelActivo === "perfil" && (
        <section className={`${styles.popover} ${styles.profilePopover}`} role="dialog" aria-label="Información del usuario">
          <div className={styles.panelHeading}>
            <div><h2>Información del usuario</h2><p>Cuenta de acceso al sistema</p></div>
            <button type="button" className={styles.closeButton} onClick={() => setPanelActivo(null)} aria-label="Cerrar">×</button>
          </div>
          {usuario ? (
            <div className={styles.userInformation}>
              <span className={styles.avatarLarge}>{usuario.slice(0, 1).toUpperCase()}</span>
              <div><strong>{usuario}</strong><span>Consultor · Miembro de la empresa</span></div>
            </div>
          ) : (
            <form className={styles.loginForm} onSubmit={iniciarSesion}>
              <p>Iniciá sesión para ver tu perfil y usar el chat de la empresa.</p>
              <label>Usuario<input autoComplete="username" required value={nombreUsuario} onChange={(event) => setNombreUsuario(event.target.value)} /></label>
              <label>Contraseña<input autoComplete="current-password" type="password" required value={contrasenia} onChange={(event) => setContrasenia(event.target.value)} /></label>
              {errorSesion && <p className={styles.panelError} role="alert">{errorSesion}</p>}
              <button className={styles.primaryButton} type="submit">Iniciar sesión</button>
            </form>
          )}
          {usuario && <Link className={styles.logoutPanelLink} href="/salir">Cerrar sesión</Link>}
          {errorSesion && usuario && <p className={styles.panelError} role="alert">{errorSesion}</p>}
        </section>
      )}

      {panelActivo === "chat" && (
        <section className={styles.chatPanel} role="dialog" aria-label="Chat global de la empresa">
          <div className={styles.chatHeading}>
            <div><h2>Chat de la empresa</h2><p>Conversá con distintos miembros del equipo</p></div>
            <button type="button" className={styles.closeButton} onClick={() => setPanelActivo(null)} aria-label="Cerrar">×</button>
          </div>
          {!usuario ? (
            <div className={styles.chatNotice}>
              <p>Iniciá sesión para consultar notificaciones y conversar con otros miembros.</p>
              <button className={styles.primaryButton} type="button" onClick={() => setPanelActivo("perfil")}>Ir a Mi perfil</button>
            </div>
          ) : (
            <div className={styles.chatBody}>
              <nav className={styles.contactList} aria-label="Miembros de la empresa">
                <h3>Miembros</h3>
                {contactos.length === 0 && !errorChat && <p className={styles.emptyState}>No hay otros miembros registrados para conversar.</p>}
                {contactos.map((contacto) => (
                  <button
                    key={contacto.id}
                    className={`${styles.contactButton} ${contacto.id === idContactoActual ? styles.contactActive : ""}`}
                    type="button"
                    onClick={() => { setContactoId(contacto.id); setErrorChat(null); }}
                  >
                    <span className={styles.contactAvatar}>{contacto.usuario.slice(0, 1).toUpperCase()}</span>
                    <span className={styles.contactName}>{contacto.usuario}</span>
                    {contacto.mensajesNoLeidos > 0 && <span className={styles.contactUnread}>{contacto.mensajesNoLeidos}</span>}
                  </button>
                ))}
              </nav>
              <div className={styles.conversation}>
                {contactoActual ? (
                  <>
                    <div className={styles.conversationHeading}><span className={styles.contactAvatar}>{contactoActual.usuario.slice(0, 1).toUpperCase()}</span><strong>{contactoActual.usuario}</strong></div>
                    {errorChat && <p className={styles.panelError} role="alert">{errorChat}</p>}
                    <div className={styles.messages} aria-live="polite">
                      {mensajes.length === 0 && !cargandoMensajes && <p className={styles.emptyState}>Todavía no hay mensajes. Iniciá la conversación.</p>}
                      {mensajes.map((mensaje) => {
                        const propio = mensaje.emisor === usuario;
                        return (
                          <article className={`${styles.message} ${propio ? styles.ownMessage : ""}`} key={mensaje.id}>
                            <p>{mensaje.contenido}</p>
                            <time dateTime={mensaje.fechaHora}>{new Date(mensaje.fechaHora).toLocaleTimeString("es-AR", { hour: "2-digit", minute: "2-digit" })}</time>
                          </article>
                        );
                      })}
                      <div ref={finMensajesRef} />
                    </div>
                    <form className={styles.messageForm} onSubmit={enviarMensaje}>
                      <label className={styles.srOnly} htmlFor="mensaje-chat">Escribí un mensaje</label>
                      <textarea id="mensaje-chat" rows={2} maxLength={2000} value={contenido} onChange={(event) => setContenido(event.target.value)} placeholder="Escribí un mensaje…" disabled={enviando} />
                      <button className={styles.primaryButton} type="submit" disabled={enviando || !contenido.trim()}>{enviando ? "Enviando…" : "Enviar"}</button>
                    </form>
                  </>
                ) : (
                  <div className={styles.chatNotice}>
                    {errorChat ? <p className={styles.panelError} role="alert">{errorChat}</p> : <p>Seleccioná un miembro para ver la conversación.</p>}
                  </div>
                )}
              </div>
            </div>
          )}
        </section>
      )}
    </header>
  );
}
