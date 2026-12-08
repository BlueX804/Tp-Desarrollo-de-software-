export default function HomePage() {
  return (
    <div style={{ maxWidth: 860, margin: '4rem auto', padding: '0 1rem', display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '1.5rem' }}>
      <div className="card">
        <h2 style={{ marginTop: 0 }}>Evaluar a Candidatos (CU 25)</h2>
        <p style={{ color: 'var(--muted)' }}>
          Portal para consultores: selección de candidatos, asignación de puesto y generación de claves de evaluación.
        </p>
        <a href="/evaluaciones" className="btn btn-dark">
          Ir a Evaluaciones
        </a>
      </div>

      <div className="card">
        <h2 style={{ marginTop: 0 }}>Completar Cuestionario (CU 26)</h2>
        <p style={{ color: 'var(--muted)' }}>
          Portal para candidatos: ingreso con documento y clave para responder la evaluación asignada.
        </p>
        <a href="/cuestionario" className="btn btn-outline">
          Ingresar al Cuestionario
        </a>
      </div>
    </div>
  );
}