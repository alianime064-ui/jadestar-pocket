# 02. Velocity & Motion Ramping

## 📈 Easing Curves
- **Linear Motion = Death of Flow**: Never leave position/scale on linear interpolation.
- **Impact Snap (Fast In / Slow Out)**:
  - Bezier tangent: `(0.1, 1.0) -> (0.2, 1.0)`
  - Used for sword slashes, punch impacts, and sudden scene jumps.
- **Tension Build (Slow In / Fast Out)**:
  - Bezier tangent: `(0.8, 0.0) -> (0.9, 0.1)`
  - Used right before an explosive action.
