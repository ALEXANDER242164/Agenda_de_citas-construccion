import { useEffect, useState } from 'react';

/**
 * Devuelve la fecha y hora actuales y se actualiza cada minuto.
 * Asi una cita pasa a "atrasada" (RF-07) sin tener que recargar la pagina.
 *
 * @param intervalMs cada cuanto se actualiza, en milisegundos (por defecto 60 s)
 */
export function useNow(intervalMs = 60_000): Date {
  const [now, setNow] = useState(() => new Date());
  useEffect(() => {
    const id = setInterval(() => setNow(new Date()), intervalMs);
    return () => clearInterval(id);
  }, [intervalMs]);
  return now;
}
