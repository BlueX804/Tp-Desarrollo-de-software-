import Link from "next/link";
import { ApiError } from "@/lib/http";
import styles from "./ordenMerito.module.css";
import { useEffect, useState } from "react";

type Props = { error: unknown; mensaje: string; resaltado?: string };

/** Banner rojo de error. Si la sesión expiró (401) ofrece ir al login. */
export default function AvisoError({ error, mensaje, resaltado }: Props) {
  const [cerrado, setCerrado] = useState(false);
  useEffect(() => {
    const timeout = window.setTimeout(() => setCerrado(true), 5 * 60 * 1000);
    return () => window.clearTimeout(timeout);
  }, [mensaje]);
  if (cerrado) return null;
  const partes = resaltado && mensaje.includes(resaltado) ? mensaje.split(resaltado) : null;
  return (
    <div className={styles.alerta} role="alert">
      <div>
      {partes ? (
        <>
          {partes[0]}
          <strong>{resaltado}</strong>
          {partes.slice(1).join(resaltado)}
        </>
      ) : (
        mensaje
      )}
      {error instanceof ApiError && (error.status === 401 || error.status === 403) && (
        <> <Link href="/login">Iniciar sesión</Link></>
      )}
      </div>
      <button type="button" className={styles.cerrarAlerta} onClick={() => setCerrado(true)} aria-label="Cerrar aviso">×</button>
    </div>
  );
}
