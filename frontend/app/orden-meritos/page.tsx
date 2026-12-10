import PantallasEnProceso from "../../components/PantallasEnProceso";
import { buscarCasoEnProceso } from "../../lib/casosEnProceso";

export default function OrdenMeritosPage() {
  const caso = buscarCasoEnProceso("cu028");
  if (!caso) throw new Error("No se encontró la pantalla de orden de mérito.");

  return <PantallasEnProceso caso={caso} />;
}
