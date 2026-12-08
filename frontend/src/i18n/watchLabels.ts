/**
 * The two Wear labels that carry a number, translated on the phone.
 *
 * The Watch mirrors whatever the phone is doing, so it should speak the
 * phone's language. Values are sent, not keys: the Watch's own resources
 * (frontend/wear/app/src/main/res) only cover the text it owns outright, and
 * these two are built from live workout data here.
 *
 * Pure. Build the labels at push time rather than caching the strings, so a
 * language change mid-workout does not leave the old wording on the wrist.
 */
import type { NextSetLabel, SupersetLabel } from '../lib/watchState.ts';
import { t } from './t.ts';

export const supersetLabel: SupersetLabel = ({ letter, index, count }) =>
  t('watch.supersetLabel', { letter, index, count });

export const nextSetLabel: NextSetLabel = ({ index, count }) =>
  t('watch.nextSetLabel', { index, count });
