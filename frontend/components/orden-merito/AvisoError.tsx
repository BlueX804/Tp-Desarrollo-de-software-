import Link from "next/link";
import { ApiError } from "@/lib/http";
import styles from "./ordenMerito.module.css";

type Props = { error: unknown; mensaje: string; resaltado?: string };

/** Banner rojo de error. Si la sesión expiró (401) ofrece ir al login. */
export default function AvisoError({ error, mensaje, resaltado }: Props) {
  const partes = resaltado && mensaje.includes(resaltado) ? mensaje.split(resaltado) : null;
  return (
    <div className={styles.alerta} role="alert">
      {partes ? (
        <>
          {partes[0]}
          <strong>{resaltado}</strong>
          {partes.slice(1).join(resaltado)}
        </>
      ) : (
        mensaje
      )}
      {error instanceof ApiError && error.status === 401 && (
        <> <Link href="/login">Iniciar sesión</Link></>
      )}
    </div>
  );
}
