import { useCallback, useEffect, useState } from 'react'
import { api, ErreurApi } from './api'
import { jour } from './dates'
import { Formulaire } from './Formulaire'
import { Graphique } from './Graphique'
import { STATUTS, type Candidature, type Saisie, type Statistiques, type Statut } from './types'

const pluriel = (n: number, mot: string) => `${n} ${mot}${n > 1 ? 's' : ''}`

interface Props {
  fermer: (raison?: string) => void
  brouillon: Partial<Saisie> | null // offre choisie sur la page « Trouver une offre »
  oublierBrouillon: () => void
}

export function Suivi({ fermer, brouillon, oublierBrouillon }: Props) {
  const [liste, setListe] = useState<Candidature[] | null>(null)
  const [stats, setStats] = useState<Statistiques | null>(null)
  const [statut, setStatut] = useState<Statut | ''>('')
  const [recherche, setRecherche] = useState('')
  const [version, setVersion] = useState(0) // augmente après chaque changement : on relit tout
  const [ouverte, setOuverte] = useState<Candidature | 'nouvelle' | null>(brouillon ? 'nouvelle' : null)
  const [message, setMessage] = useState('')
  const [erreur, setErreur] = useState('')

  /** Session expirée : retour à la connexion. Sinon l'appelant affiche l'erreur. */
  const sessionFinie = useCallback(
    (e: unknown) => {
      if (!(e instanceof ErreurApi) || e.code !== 401) return false
      fermer('Votre session est terminée, reconnectez-vous.')
      return true
    },
    [fermer],
  )

  const signaler = useCallback(
    (e: unknown) => {
      if (!sessionFinie(e)) setErreur((e as Error).message)
    },
    [sessionFinie],
  )

  useEffect(() => {
    const demande = new AbortController() // une nouvelle frappe annule la recherche précédente
    const attente = setTimeout(
      () =>
        api
          .lister(statut, recherche, demande.signal)
          .then((l) => {
            setListe(l)
            setErreur('')
          })
          .catch((e) => demande.signal.aborted || signaler(e)),
      recherche ? 200 : 0,
    )
    return () => {
      clearTimeout(attente)
      demande.abort()
    }
  }, [statut, recherche, version, signaler])

  useEffect(() => {
    const demande = new AbortController()
    api
      .statistiques(demande.signal)
      .then(setStats)
      .catch((e) => demande.signal.aborted || signaler(e))
    return () => demande.abort()
  }, [version, signaler])

  function fermerFormulaire() {
    setOuverte(null)
    oublierBrouillon()
  }

  function termine(texte: string) {
    fermerFormulaire()
    setMessage(texte)
    setVersion((v) => v + 1)
  }

  async function relancer(c: Candidature) {
    try {
      const suite = await api.relancer(c.id)
      termine(`${c.entreprise} : relance notée, prochain rappel le ${jour(suite.dateRelance!)}`)
    } catch (e) {
      signaler(e)
    }
  }

  const filtre = statut !== '' || recherche.trim() !== ''

  return (
    <>
      <main className="suivi">
        <section className="resume">
          <div className="chiffres">
            <h1>
              {!stats
                ? 'Chargement…'
                : stats.aRelancer
                  ? `${pluriel(stats.aRelancer, 'entreprise')} à relancer`
                  : 'Rien à relancer aujourd’hui'}
            </h1>
            {stats && (
              <p>
                {pluriel(stats.total, 'candidature')}, {stats.tauxReponse} % de réponses,{' '}
                {pluriel(stats.parStatut.ENTRETIEN, 'entretien')} en cours.
              </p>
            )}
            <button className="principal" onClick={() => setOuverte('nouvelle')}>Ajouter une candidature</button>
          </div>
          {stats && <Graphique parMois={stats.parMois} />}
        </section>

        <div className="filtres">
          <div className="onglets" role="group" aria-label="Filtrer par statut">
            <button aria-pressed={statut === ''} onClick={() => setStatut('')}>
              Toutes <span>{stats?.total}</span>
            </button>
            {(Object.keys(STATUTS) as Statut[]).map((s) => (
              <button key={s} aria-pressed={statut === s} onClick={() => setStatut(s)}>
                {STATUTS[s]} <span>{stats?.parStatut[s]}</span>
              </button>
            ))}
          </div>
          <input type="search" aria-label="Rechercher une entreprise ou un poste" placeholder="Entreprise ou poste"
            value={recherche} onChange={(e) => setRecherche(e.target.value)} />
        </div>

        <p className="message" role="status">{message}</p>
        {erreur && (
          <p className="alerte" role="alert">
            {erreur} <button className="lien" onClick={() => setVersion((v) => v + 1)}>Réessayer</button>
          </p>
        )}

        {liste?.length === 0 && (
          <p className="vide">
            {filtre ? 'Aucune candidature ne correspond à ce filtre.' : 'Ajoutez votre première candidature pour commencer le suivi, ou cherchez une offre.'}
          </p>
        )}

        <ul className="candidatures">
          {liste?.map((c) => (
            <li key={c.id} className={c.aRelancer ? 'urgente' : undefined}>
              <div className="quoi">
                <button className="entreprise" onClick={() => setOuverte(c)} aria-label={`Modifier ${c.entreprise}`}>
                  {c.entreprise}
                </button>
                <p>{c.poste}{c.lieu && `, ${c.lieu}`}</p>
                {c.notes && <p className="notes">{c.notes}</p>}
                {c.lien && <a href={c.lien} target="_blank" rel="noopener noreferrer">Voir l’annonce</a>}
              </div>
              <p className="quand">
                Envoyée le {jour(c.dateEnvoi)}
                {c.dateRelance && (c.statut === 'ENVOYEE' || c.statut === 'RELANCEE') && (
                  <span>{c.aRelancer ? 'À relancer depuis le' : 'Relance le'} {jour(c.dateRelance)}</span>
                )}
              </p>
              <p className="statut" data-statut={c.statut}>{STATUTS[c.statut]}</p>
              <div className="geste">
                {c.aRelancer && (
                  <button className="secondaire" onClick={() => relancer(c)} aria-label={`J’ai relancé ${c.entreprise}`}>
                    J’ai relancé
                  </button>
                )}
              </div>
            </li>
          ))}
        </ul>
      </main>

      {ouverte && (
        <Formulaire candidature={ouverte === 'nouvelle' ? null : ouverte} brouillon={brouillon}
          fermer={fermerFormulaire} enregistre={termine} echec={sessionFinie} />
      )}
    </>
  )
}
