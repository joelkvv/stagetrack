import { expect, test } from 'vitest'
import { ecrireCriteres, lireCriteres } from './adresse'

test('les critères survivent à un aller-retour dans l’adresse', () => {
  const criteres = { quoi: 'C++ & java', ou: 'Saint-Malo', stage: false, page: 3 }
  expect(lireCriteres(ecrireCriteres(criteres))).toEqual(criteres)
})

test('valeurs par défaut et autres pages', () => {
  expect(lireCriteres('#offres')).toEqual({ quoi: '', ou: '', stage: true, page: 1 })
  expect(lireCriteres('#offres?page=abc')?.page).toBe(1)
  expect(lireCriteres('#suivi')).toBeNull()
  expect(lireCriteres('')).toBeNull()
})
