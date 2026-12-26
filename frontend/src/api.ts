import type { Criteres } from './adresse'
import type { Candidature, PageOffres, Saisie, Session, Statistiques, Statut } from './types'

const CLE = 'stagetrack.session'

export function lireSession(): Session | null {
  try {
    return JSON.parse(localStorage.getItem(CLE) ?? 'null')
  } catch {
    return null
  }
}

export function garderSession(session: Session | null) {
  if (session) localStorage.setItem(CLE, JSON.stringify(session))
  else localStorage.removeItem(CLE)
}

/** Erreur renvoyée par l'API, avec le détail de chaque champ incorrect. */
export class ErreurApi extends Error {
  constructor(
    message: string,
    readonly code: number,
    readonly champs: Record<string, string> = {},
  ) {
    super(message)
  }
}

async function appeler<T>(methode: string, chemin: string, corps?: unknown, signal?: AbortSignal): Promise<T> {
  const entetes: Record<string, string> = {}
  const session = lireSession()
  if (session && !/^\/(auth|offres)\b/.test(chemin)) entetes.Authorization = `Bearer ${session.jeton}`
  if (corps !== undefined) entetes['Content-Type'] = 'application/json'

  let reponse: Response
  try {
    reponse = await fetch('/api' + chemin, {
      method: methode,
      headers: entetes,
      body: corps === undefined ? undefined : JSON.stringify(corps),
      signal,
    })
  } catch (e) {
    if (signal?.aborted) throw e
    throw new ErreurApi('Le serveur ne répond pas. Vérifiez votre connexion et réessayez.', 0)
  }
  if (reponse.status === 204) return undefined as T
  const contenu = await reponse.json().catch(() => null)
  if (!reponse.ok) {
    throw new ErreurApi(contenu?.detail ?? 'Une erreur est survenue, réessayez.', reponse.status, contenu?.erreurs)
  }
  return contenu as T
}

export const api = {
  connecter: (email: string, motDePasse: string) =>
    appeler<Session>('POST', '/auth/connexion', { email, motDePasse }),
  inscrire: (prenom: string, email: string, motDePasse: string) =>
    appeler<Session>('POST', '/auth/inscription', { prenom, email, motDePasse }),
  demo: () => appeler<Session>('POST', '/auth/demo'),

  offres: ({ quoi, ou, stage, page }: Criteres, signal: AbortSignal) =>
    appeler<PageOffres>(
      'GET',
      `/offres?${new URLSearchParams({ quoi, ou, stage: String(stage), page: String(page) })}`,
      undefined,
      signal,
    ),

  lister: (statut: Statut | '', recherche: string, signal: AbortSignal) => {
    const filtres = new URLSearchParams()
    if (statut) filtres.set('statut', statut)
    if (recherche.trim()) filtres.set('recherche', recherche.trim())
    return appeler<Candidature[]>('GET', `/candidatures?${filtres}`, undefined, signal)
  },
  creer: (saisie: Saisie) => appeler<Candidature>('POST', '/candidatures', saisie),
  modifier: (id: number, saisie: Saisie) => appeler<Candidature>('PUT', `/candidatures/${id}`, saisie),
  relancer: (id: number) => appeler<Candidature>('POST', `/candidatures/${id}/relance`),
  supprimer: (id: number) => appeler<void>('DELETE', `/candidatures/${id}`),
  statistiques: (signal: AbortSignal) => appeler<Statistiques>('GET', '/statistiques', undefined, signal),
}
