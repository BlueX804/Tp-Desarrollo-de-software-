"use client";

// CU 01 — Autenticar usuario (consultor). El acceso del candidato ("Realizar cuestionario")
// depende de CU 26 y todavía no tiene endpoint: la pestaña queda deshabilitada.

import { useRouter } from "next/navigation";
import { useEffect, useRef, useState, type FormEvent } from "react";
import { emitirAlertaSonora } from "@/lib/alertaSonora";
import { ApiError, apiPost } from "@/lib/http";
import styles from "./login.module.css";

const MAX_USUARIO = 15; // longitud máxima del LDAP (CU 01, reglas)
const MAX_CONTRASENIA = 20;

type Sesion = { usuario: string };

export default function LoginPage() {
  const router = useRouter();
  const usuarioRef = useRef<HTMLInputElement>(null);
  const [usuario, setUsuario] = useState("");
  const [contrasenia, setContrasenia] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    usuarioRef.current?.focus();
  }, []);

  // Flujo 5.A: mensaje, alerta sonora y, al cerrar el mensaje, se blanquean los campos.
  function rechazar(mensaje: string) {
    setError(mensaje);
    emitirAlertaSonora();
  }

  function cerrarError() {
    setError(null);
    setUsuario("");
    setContrasenia("");
    usuarioRef.current?.focus();
  }

  async function ingresar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (usuario.trim() === "" || contrasenia === "") {
      rechazar("Complete el usuario y la contraseña.");
      return;
    }
    setEnviando(true);
    try {
      await apiPost<Sesion>("/api/auth/login", { usuario: usuario.trim(), contrasenia });
      router.push("/");
    } catch (error) {
      if (error instanceof ApiError && (error.status === 401 || error.status === 400)) {
        rechazar("El usuario o la contraseña no son válidos");
      } else {
        rechazar(error instanceof Error ? error.message : "No se pudo iniciar sesión");
      }
    } finally {
      setEnviando(false);
    }
  }

  return (
    <main className={styles.pantalla}>
      <section className={styles.tarjeta}>
        <p className={styles.marca}>CAPIT@L HUMANO</p>
        <h1>Iniciar sesión</h1>

        <div className={styles.pestanias} role="group" aria-label="Tipo de acceso">
          <button type="button" className={`${styles.pestania} ${styles.pestaniaActiva}`} aria-pressed="true">
            Ingresar como usuario
          </button>
          <button type="button" className={styles.pestania} disabled title="Disponible con el CU 26 (Completar cuestionario)">
            Realizar cuestionario
          </button>
        </div>

        {error && (
          <div className={styles.aviso} role="alert">
            {error}
            <button type="button" onClick={cerrarError}>Cerrar</button>
          </div>
        )}

        <form onSubmit={ingresar} noValidate>
          <div className={styles.campo}>
            <label htmlFor="usuario">Usuario</label>
            <input
              id="usuario"
              ref={usuarioRef}
              className={styles.entrada}
              type="text"
              autoComplete="username"
              maxLength={MAX_USUARIO}
              value={usuario}
              disabled={error !== null}
              // el identificador siempre va en mayúsculas, sin importar bloqmayús
              onChange={(e) => setUsuario(e.target.value.toUpperCase())}
            />
          </div>
          <div className={styles.campo}>
            <label htmlFor="contrasenia">Contraseña</label>
            <input
              id="contrasenia"
              className={styles.entrada}
              type="password"
              autoComplete="current-password"
              maxLength={MAX_CONTRASENIA}
              value={contrasenia}
              disabled={error !== null}
              onChange={(e) => setContrasenia(e.target.value)}
            />
          </div>
          <button type="submit" className={styles.boton} disabled={enviando || error !== null}>
            {enviando ? "Ingresando…" : "Ingresar"}
          </button>
        </form>
      </section>
    </main>
  );
}
