"use client";

import { useEffect } from "react";
import styles from "./avisoSistema.module.css";

type Props = { mensaje: string; detalles?: string[]; campos?: string[]; onClose: () => void };

export default function AvisoSistema({ mensaje, detalles = [], campos = [], onClose }: Props) {
  useEffect(() => {
    const timeout = window.setTimeout(onClose, 5 * 60 * 1000);
    return () => window.clearTimeout(timeout);
  }, [mensaje, detalles, onClose]);

  return (
    <div className={styles.aviso} role="alert" aria-live="assertive">
      <div>
        <strong>{mensaje}</strong>
        {detalles.length > 0 && <ul>{detalles.map((detalle) => <li key={detalle}>{detalle}</li>)}</ul>}
        {campos.length > 0 && <p className={styles.campos}>Revisá estos campos: {campos.join(", ")}.</p>}
      </div>
      <button type="button" onClick={onClose} aria-label="Cerrar aviso">×</button>
    </div>
  );
}
