import { expect, test } from 'vitest'
import { dansJours, jour, moisLong } from './dates'

test('dansJours passe au mois et à l’année suivants', () => {
  expect(dansJours(7, new Date(2026, 11, 28, 23, 59))).toBe('2027-01-04')
  expect(dansJours(0, new Date(2026, 2, 5))).toBe('2026-03-05')
})

test('les dates ne changent pas de jour selon le fuseau', () => {
  expect(jour('2026-01-01')).toBe('1 janv. 2026')
  expect(moisLong('2026-08')).toBe('août 2026')
})
