import { useEffect, useState, type FormEvent } from 'react'
import { ecrireCriteres, type Criteres } from './adresse'
import { api } from './api'
import { Champ } from './Champ'
import { jour } from './dates'
import type { Offre, PageOffres } from './types'

export function Offres({ criteres, suivre }: { criteres: Criteres; suivre: (offre: Offre) => void }) {
  const { quoi, ou, stage, page } = criteres
  const [resultat, setResultat] = useState<PageOffres | null>(null)
  const [erreur, setErreur] = useState('')
  const [essai, setEssai] = useState(0)

  useEffect(() => {
    setResultat(null)
    setErreur('')
    if (!quoi) return
    const demande = new AbortController()
    api
      .offres({ quoi, ou, stage, page }, demande.signal)
      .then(setResultat)
      .catch((e) => demande.signal.aborted || setErreur((e as Error).message))
    return () => demande.abort()
  }, [quoi, ou, stage, page, essai])

  function chercher(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const f = new FormData(e.currentTarget)
    const mots = String(f.get('quoi')).trim()
    if (!mots) return
    location.hash = ecrireCriteres({ quoi: mots, ou: String(f.get('ou')).trim(), stage: f.has('stage'), page: 1 })
    setEssai((n) => n + 1)
  }

  const allerPage = (n: number) => {
    location.hash = ecrireCriteres({ ...criteres, page: n })
    window.scrollTo(0, 0)
  }

  return (
    <main className="suivi">
      <h1>Trouver une offre</h1>
      {/* key : le formulaire reprend les critères de l'adresse quand on revient en arrière */}
      <form className="recherche" key={`${quoi}|${ou}|${stage}`} onSubmit={chercher}>
        <Champ nom="Métier ou technologie" type="text" name="quoi" maxLength={100} required
          placeholder="développeur java" defaultValue={quoi} />
        <Champ nom="Ville" type="text" name="ou" maxLength={100} placeholder="Rennes" defaultValue={ou} />
        <label className="case">
          <input type="checkbox" name="stage" defaultChecked={stage} /> Stages seulement
        </label>
        <button className="principal">Chercher</button>
      </form>

      {erreur && (
        <p className="alerte" role="alert">
          {erreur} <button className="lien" onClick={() => setEssai((n) => n + 1)}>Réessayer</button>
        </p>
      )}
      <p className="aide" role="status">
        {!quoi
          ? 'Les offres viennent d’Adzuna et couvrent la France. Vous postulez sur le site de l’annonce.'
          : !resultat && !erreur
            ? 'Recherche en cours…'
            : resultat?.offres.length === 0
              ? 'Aucune offre trouvée. Essayez un mot plus général ou retirez la ville.'
              : ''}
      </p>

      <ul className="candidatures offres">
        {resultat?.offres.map((o) => (
          <li key={o.id}>
            <div className="quoi">
              <a className="entreprise" href={o.lien} target="_blank" rel="noopener noreferrer">{o.titre}</a>
              <p>{[o.entreprise, o.lieu].filter(Boolean).join(', ')}</p>
              {o.extrait && <p className="notes">{o.extrait}</p>}
              <p className="quand">
                {o.publieeLe && `Publiée le ${jour(o.publieeLe)}`}
              </p>
            </div>
            <div className="geste">
              <button className="secondaire" onClick={() => suivre(o)} aria-label={`Suivre l’offre ${o.titre}`}>
                Suivre cette offre
              </button>
              {/* mention demandée par les conditions d'Adzuna : 116 x 23 pixels au minimum */}
              <a className="adzuna" href="https://www.adzuna.fr" target="_blank" rel="noopener noreferrer">Adzuna</a>
            </div>
          </li>
        ))}
      </ul>

      {resultat && (page > 1 || resultat.suite) && (
        <nav className="pages" aria-label="Pages de résultats">
          <button className="secondaire" disabled={page === 1} onClick={() => allerPage(page - 1)}>Précédentes</button>
          <span>Page {page}</span>
          <button className="secondaire" disabled={!resultat.suite || page >= 20} onClick={() => allerPage(page + 1)}>Suivantes</button>
        </nav>
      )}
    </main>
  )
}
