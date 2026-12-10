import { notFound } from "next/navigation";
import PantallasEnProceso from "../../../components/PantallasEnProceso";
import { buscarCasoEnProceso, CASOS_EN_PROCESO } from "../../../lib/casosEnProceso";

export function generateStaticParams() {
  return CASOS_EN_PROCESO.map(({ slug }) => ({ codigo: slug }));
}

export default async function CasoEnProcesoPage({ params }: { params: Promise<{ codigo: string }> }) {
  const { codigo } = await params;
  const caso = buscarCasoEnProceso(codigo);
  if (!caso) notFound();

  return <PantallasEnProceso caso={caso} />;
}
