import { moisCourt, moisLong } from './dates'
import type { Statistiques } from './types'

/** Candidatures envoyées par mois. Une seule série : la valeur est écrite sur chaque barre. */
export function Graphique({ parMois }: { parMois: Statistiques['parMois'] }) {
  const max = Math.max(1, ...parMois.map((m) => m.nombre))
  return (
    <figure className="graphique">
      <figcaption>Candidatures envoyées par mois</figcaption>
      <ul>
        {parMois.map((m) => (
          <li key={m.mois} title={`${moisLong(m.mois)} : ${m.nombre}`}>
            <span className="valeur">{m.nombre}</span>
            <span className="barre" style={{ height: `${(m.nombre / max) * 84}px` }} />
            <span className="mois">{moisCourt(m.mois)}</span>
          </li>
        ))}
      </ul>
    </figure>
  )
}
