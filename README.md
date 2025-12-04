# SpaceShooterPackE

Retro 2D space shooter built with Java (AWT/Swing). Pilot a spaceship, survive enemy waves, collect power‑ups, and defeat the final boss.

## Quick Summary
- Language: Java (AWT / Swing)
- Entry point: `Main` (src/)
- Source: `src/` (game/, utils/)
- Resources: `resources/` (images, sounds)
- Run (Windows): `run.bat` (compiles and runs)

## Controls
- Move: Arrow keys or WASD  
- Fire: Z or SPACE (hold for continuous fire)  
- Auto-fire toggle: X (optional)  
- Pause: P  
- Restart (on game over): R

## Features
- Wave-based enemy system with 6 formations and multiple variants (STANDARD, FAST, HEAVY, AGGRESSIVE, STEALTH)  
- Final Boss with multiple attack patterns (spiral, burst, sweep, meteors)  
- 3 power-ups:
  - Laser (increased bullet power)
  - Shield (blocks one hit)
  - Orb (multi-shot pattern)
- BulletPool object pool to reduce GC and maintain FPS  
- Explosion effects, HUD, highscore persistence (`highscore.txt`)

## Architecture (modules)
- GamePanel: main loop, render, state management, collision handling  
- Player: movement, firing, power-up handling, draw logic  
- EnemyManager: wave/formation spawner, controls enemy firing limits  
- Enemy / Boss: base & specialized behaviors (movement, shooting, health)  
- Bullet / BulletPool: projectile behavior + pooling (performance)  
- PowerUp (1..3): visual and effect subclasses  
- utils: ResourceLoader, SoundManager, ScoreManager, SaveManager

## Run / Build
Windows (project root):
```
./run.bat           # compile & run
./build.bat         # build jar (if provided)
```
Manual:
```
javac -d out $(find src -name '*.java')
java -cp out Main
```

## Troubleshooting (common)
- No player bullets:
  - Ensure `BulletPool` is instantiated before `Player` in `GamePanel`.
  - Verify game calls `bulletPool.updateAll()` each frame and draws `bulletPool.activeBullets()`.
  - Confirm key handlers set player firing state (hold Z/SPACE or use auto-fire X).
  - Check `Bullet.activate()` sets `active = true` and `BulletPool.obtainBullet()` returns inactive bullets.
- Compilation errors: run `./run.bat` and inspect the compiler output; fix missing method signatures or uninitialized final fields.
- Missing assets: place images/sounds in `resources/` and ensure `ResourceLoader` expects their path.

## Extending the project (ideas)
- Add difficulty scaling and more boss phases  
- Add sprite animations, particle system, and parallax background  
- Implement leaderboards and settings screen  
- Add co‑op mode or local 2‑player

## Credits & License
Open source (modify and reuse). Add attribution for any third‑party assets used.