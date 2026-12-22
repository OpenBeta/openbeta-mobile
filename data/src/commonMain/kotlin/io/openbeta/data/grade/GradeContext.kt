package io.openbeta.data.grade

/**
 * Regional variation of the grading systems used in an area. Determines which grade scales the API accepts for climbs
 * in the area.
 */
enum class GradeContext {
  /** Alaska, United States. */
  ALSK,

  /** Australia. */
  AU,

  /** Brazil. */
  BRZ,

  /** Finland. */
  FIN,

  /** France. */
  FR,

  /** Hong Kong. */
  HK,

  /** Norway. */
  NWG,

  /** Poland. */
  POL,

  /** South Africa. */
  SA,

  /** Sweden. */
  SWE,

  /** Saxony. */
  SX,

  /** UIAA scale. */
  UIAA,

  /** United Kingdom. */
  UK,

  /** United States, which uses YDS and the V-scale. */
  US,

  /** A grade context this version of the app doesn't know about. */
  UNKNOWN,
}
