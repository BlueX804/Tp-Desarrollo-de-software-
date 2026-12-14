"use client";

import { useCallback, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import styles from "./page.module.css";

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

export default function SalirPage() {
  const router = useRouter();
  const [error, setError] = useState<string | null>(null);

  const cerrarSesion = useCallback(async () => {
    try {
      const respuesta = await fetch(`${API_URL}/api/auth/logout`, {
        method: "POST",
        credentials: "include",
      });
      if (!respuesta.ok && respuesta.status !== 401) {
        throw new Error(`No se pudo cerrar la sesión (estado ${respuesta.status}).`);
      }
      sessionStorage.removeItem("accessToken");
      sessionStorage.removeItem("refreshToken");
      localStorage.removeItem("accessToken");
      localStorage.removeItem("refreshToken");
      router.replace("/login");
    } catch (e) {
      setError(e instanceof Error ? e.message : "No se pudo cerrar la sesión.");
    }
  }, [router]);

  useEffect(() => {
    // La navegación ocurre al terminar el cierre de sesión; la regla no infiere esa frontera asíncrona.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    void cerrarSesion();
  }, [cerrarSesion]);

  return (
    <main className={styles.page}>
      <section className={styles.card}>
        <span className={styles.mark}>{error ? "!" : "✓"}</span>
        <h1>{error ? "No se pudo cerrar la sesión" : "Cerrando sesión"}</h1>
        <p>{error ?? "Volviendo al inicio…"}</p>
        {error ? <button className={styles.button} type="button" onClick={() => { setError(null); void cerrarSesion(); }}>Reintentar</button> : <Link className={styles.button} href="/">Ir al inicio</Link>}
      </section>
    </main>
  );
}
