# General MDCAT Physics Numerical Library — coverage plan

## Scope and authority

Target a general Pakistan MDCAT preparation library, using the Pakistan Medical & Dental Council / Pakistan Medical and Dental Council (PM&DC) Uniform Curriculum MDCAT 2025 as the curriculum baseline. PM&DC's public notice dated 19 May 2026 says that the MDCAT-2025 curriculum applies to MDCAT-2026. This document is a content plan, not a claim that any future cycle's syllabus is fixed; verify PM&DC again when a newer exam-cycle curriculum is published.

Official sources:
- [PM&DC Uniform Curriculum MDCAT 2025 PDF](https://www.pmdc.pk/Documents/Syllabus/Uniform%20Curriculum%20MDCAT-2025%20%20Final%20%2826-05-2025%29.pdf)
- [PM&DC notice confirming use for MDCAT 2026](https://www.pmdc.pk/Documents/Others/Public%20Notice%20Regarding%20MDCAT-2026%20Date%20Announcement.pdf)

The official paper comprises 180 MCQs: Biology 81, Chemistry 45, Physics 36, English 9, Logical Reasoning 9. The difficulty distribution is 15% Easy, 70% Moderate and 15% Difficult. These are whole-paper weights; PM&DC does not allocate a fixed question count to each Physics unit in the curriculum.


## General MDCAT library organization

The requested target is the **general MDCAT syllabus**, not a single textbook or board-specific Physics course. Organize the learning library under the five paper subjects and keep subject/topic/unit/learning-outcome metadata on every item:

| Subject | Whole-paper weight | Initial content treatment |
|---|---:|---|
| Biology | 81 MCQs | Chapter/topic-based conceptual and application MCQs; diagrams and other supported rich content where useful |
| Chemistry | 45 MCQs | Topic-based conceptual, reaction, calculation and interpretation MCQs; numerical templates only where the learning outcome needs repeatable quantitative practice |
| Physics | 36 MCQs | Conceptual MCQs plus the comprehensive numerical-template library in this plan |
| English | 9 MCQs | Grammar, vocabulary, comprehension and usage question sets |
| Logical Reasoning | 9 MCQs | Pattern, sequence, deduction and other syllabus-aligned reasoning items |

These weights describe the official paper, not an assumed per-chapter quota. Keep question formats typed: use Numerical only for parameterized quantitative problems; use MCQ or another supported format for conceptual and reasoning outcomes. A global General MDCAT practice mode can draw across subjects, while subject, unit/chapter and topic filters remain available. Keep numerical templates in the dedicated Numerical Practice destination and do not mix them into ordinary flashcard review scheduling.

Physics is the first detailed content-authoring module because the user specifically asked whether Numerical Practice could cover all Physics numericals. The other four subjects are part of the general syllabus library scope, but this batch does not pretend that their full question banks have already been authored.

## Physics curriculum coverage — all 16 units

Each applicable learning outcome should map to at least one authored template family, not just one fixed question. Templates should be classified as numerical, conceptual, or both based on the official outcome. The following are candidate numerical families derived from the curriculum's named topics and stated calculation/problem-solving outcomes; they are not a claim that every subtopic is itself numerical.

| Unit | Official unit name | Candidate numerical families |
|---|---|---|
| 1 | Vectors and Equilibrium | Rectangular components; resultant magnitude/direction; scalar and vector products; angle-dependent vector calculations |
| 2 | Force and Motion | Displacement/velocity/acceleration; motion graphs; projectile height/range/time/angle; Newton's second law; momentum and impulse; one-dimensional elastic/inelastic collision problems |
| 3 | Work and Energy | Work by a force; kinetic and gravitational potential energy; work-energy changes; power; efficiency and energy-loss calculations |
| 4 | Rotational and Circular Motion | Radian/degree/revolution conversions; angular displacement and velocity; linear-angular displacement, velocity and acceleration relations |
| 5 | Fluid Dynamics | Continuity equation; flow speed and cross-sectional area; Bernoulli pressure/speed/height comparisons; contextual blood-flow problems where supported |
| 6 | Waves | Wave speed, frequency and wavelength; sound speed; stationary waves; string and organ-pipe modes; SHM period/frequency/displacement/velocity/acceleration/energy |
| 7 | Thermodynamics | Heat and specific heat; molar specific heat; work during volume change; first-law energy accounting; ideal-gas heat-capacity relation |
| 8 | Electrostatics | Coulomb force (including medium); electric field from one or two charges; potential and potential energy; capacitor quantities and RC charge/discharge where supported by the taught model |
| 9 | Current Electricity | Current, charge and time; Ohm's law; resistance and resistivity; temperature dependence; cells with internal resistance; maximum power transfer |
| 10 | Electromagnetism | Magnetic flux and orientation; force on moving charges; charged-particle circular path/radius/time in a perpendicular magnetic field |
| 11 | Electromagnetic Induction | Induced emf from rate of flux change; coil turns; direction reasoning under Lenz's law; transformer turns/voltage/current and transmission examples |
| 12 | Alternating Current | Period, frequency, angular frequency, phase relationships; AC in resistors/capacitors/inductors and waveform quantities within syllabus scope |
| 13 | Electronics | Diode/rectifier input-output quantities only where the official curriculum and standard course treatment support a quantitative task; otherwise keep as conceptual MCQs |
| 14 | Dawn of Modern Physics | Photon energy/frequency/wavelength relations and unit conversions |
| 15 | Atomic Spectra | Photon energy associated with spectral transitions and wavelength/frequency conversions where supported by the relevant learning content |
| 16 | Nuclear Physics | Decay constant; half-life; activity/rate of decay; remaining nuclei/fraction after elapsed time |

## Required template quality

For each formula or linked equation family:

1. Create a coverage record linked to the official unit, subtopic and learning-outcome number.
2. Author several distinct stem patterns: direct substitution, solve-for-another-variable, multi-step, contextual/application, and unit-conversion variants as applicable.
3. Use sensible ranges, integer/decimal restrictions, positivity and non-zero constraints, equation-domain checks, and linked-variable dependencies.
4. Generate fresh values per attempt and make every displayed prompt, working, correct answer and grading tolerance refer to the same generated attempt.
5. Include exact units, alternate accepted units only when conversion is implemented, significant figures and tolerances appropriate to the physical quantity.
6. Run a many-seed validation sweep to detect division by zero, impossible roots, negative physical magnitudes where disallowed, duplicate MCQ options, rounding mismatches and answer-unit failures.
7. Independently verify worked examples against trusted calculations before marking a template Verified.
8. Maintain Easy / Moderate / Difficult metadata, aiming for the official paper-level difficulty mix in mock exams without inventing unit-level weights absent from the official curriculum.

## StudyForge integration requirements

- Keep one shared question library and the existing typed `Numerical` processor/destination.
- Numerical templates remain Draft until individually reviewed and Verified in Library.
- Verified templates appear in Numerical Practice; question selection filters by subject/chapter or all chapters.
- Numerical attempts regenerate values on a new attempt / Next action and do not modify ordinary FSRS review history.
- The standard Review and Exam routes must not render raw template JSON or place a Numerical template into generic Flashcard behavior.
- General MDCAT content outside Physics numerical practice should be supplied through its appropriate type and processor (MCQ, Matching, True/False, etc.), not forced through the numerical engine.

## Numerical engine unit support and boundaries (Batch 41.80)

The current deterministic unit registry supports the following response-conversion families. This is a list of supported unit labels, not a claim that every listed unit has already been used in a verified question template.

| Quantity | Supported labels / examples |
|---|---|
| Length | m, cm, mm, km, µm, nm |
| Time / mass | s, ms, min, h; kg, g, mg |
| Area / volume / density | m², cm², mm², km²; m³, cm³, mm³, L, mL; kg/m³, g/cm³ |
| Speed / acceleration | m/s, km/h, m/h, cm/s, km/s; m/s², cm/s² |
| Force / energy / power | N, kN, mN; J, kJ, mJ, MJ, eV, MeV, cal; W, kW, mW, MW |
| Pressure | Pa, kPa, MPa, bar, atm, mmHg |
| Electricity | C, mC, µC, nC; V, kV, mV; Ω, kΩ, mΩ, ohm; Hz, kHz, MHz |
| Magnetism / capacitance | T, mT, µT; Wb, mWb; F, µF, nF |
| Angle / temperature | rad, degree, deg, °; K only |

SI symbols are case-sensitive where prefixes change meaning (`mJ` vs `MJ`, `mW` vs `MW`). Superscript forms such as `m²`, `cm³` and `m/s²` are normalized. Celsius/Fahrenheit are intentionally unsupported because their conversions require offsets rather than a multiplicative factor. The current registry converts learner response units to the template answer unit and rejects dimension mismatches; it does not infer or prove dimensional consistency of the author's formula. Authors must independently check formula dimensions and use the correct `answerUnit`.

## Delivery order

1. Finish and device-verify the Study workspace navigation and question-transition performance update.
2. Establish the full 16-unit coverage matrix with explicit learning-outcome references.
3. Implement core equation families for Units 1–6, then 7–12, then 13–16.
4. Run generation/property tests at each major unit group and full Android/Room acceptance at the content milestone.
5. Build a reproducible `.sfq.json` pack with multiple templates per applicable unit, expected generated examples, and intentional-invalid edge cases for import/verify testing.
