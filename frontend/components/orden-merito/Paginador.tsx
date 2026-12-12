"use client";

import styles from "./ordenMerito.module.css";

type Props = {
  /** Página actual, desde 1. */
  pagina: number;
  totalPaginas: number;
  onCambiar: (pagina: number) => void;
};

/** Siempre la primera, la última y las vecinas de la actual; "…" en los saltos. */
export function rangoDePaginas(actual: number, total: number): (number | "…")[] {
  if (total <= 7) return Array.from({ length: total }, (_, i) => i + 1);
  const visibles = new Set([1, 2, total - 1, total, actual - 1, actual, actual + 1]);
  const ordenadas = [...visibles].filter((p) => p >= 1 && p <= total).sort((a, b) => a - b);
  const resultado: (number | "…")[] = [];
  ordenadas.forEach((p, i) => {
    if (i > 0 && p - ordenadas[i - 1] > 1) resultado.push("…");
    resultado.push(p);
  });
  return resultado;
}

/** Paginador "← 1 2 3 … 67 68 →". No se muestra si hay una sola página. */
export default function Paginador({ pagina, totalPaginas, onCambiar }: Props) {
  if (totalPaginas <= 1) return null;
  return (
    <nav className={styles.paginador} aria-label="Paginación">
      <button type="button" aria-label="Página anterior" disabled={pagina <= 1} onClick={() => onCambiar(pagina - 1)}>←</button>
      {rangoDePaginas(pagina, totalPaginas).map((p, i) =>
        p === "…" ? (
          <span key={`gap-${i}`} className={styles.gap} aria-hidden="true">…</span>
        ) : (
          <button
            key={p}
            type="button"
            className={p === pagina ? styles.actual : undefined}
            aria-label={`Página ${p}`}
            aria-current={p === pagina ? "page" : undefined}
            onClick={() => onCambiar(p)}
          >
            {p}
          </button>
        ),
      )}
      <button type="button" aria-label="Página siguiente" disabled={pagina >= totalPaginas} onClick={() => onCambiar(pagina + 1)}>→</button>
    </nav>
  );
}
