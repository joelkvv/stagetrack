export type Statut = 'ENVOYEE' | 'RELANCEE' | 'ENTRETIEN' | 'ACCEPTEE' | 'REFUSEE'

export const STATUTS: Record<Statut, string> = {
  ENVOYEE: 'Envoyée',
  RELANCEE: 'Relancée',
  ENTRETIEN: 'Entretien',
  ACCEPTEE: 'Acceptée',
  REFUSEE: 'Refusée',
}

export interface Saisie {
  entreprise: string
  poste: string
  lieu: string | null
  lien: string | null
  notes: string | null
  dateEnvoi: string
  dateRelance: string | null
  statut: Statut
}

export interface Candidature extends Saisie {
  id: number
  aRelancer: boolean
}

export interface Statistiques {
  total: number
  aRelancer: number
  tauxReponse: number
  parStatut: Record<Statut, number>
  parMois: { mois: string; nombre: number }[]
}

export interface Session {
  jeton: string
  prenom: string
  demo: boolean
}

export interface Offre {
  id: string
  titre: string
  entreprise: string | null
  lieu: string | null
  extrait: string | null
  publieeLe: string | null
  lien: string
}

export interface PageOffres {
  offres: Offre[]
  suite: boolean
}
