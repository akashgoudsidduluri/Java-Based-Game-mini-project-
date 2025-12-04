# SpaceShooterPackE

Retro 2D space shooter built with Java (AWT/Swing). Pilot a spaceship, survive wave-based enemies, collect power‑ups, and defeat the final boss.

## Quick Summary
- Language: Java (AWT / Swing)
- Entry point: `game.Main`
- Source: `src/` (game/, utils/)
- Resources: `resources/` (images, sounds)
- Build output: `bin/`

## Controls
- Move: Arrow keys or WASD  
- Fire: Z or SPACE (hold for continuous fire)  
- Auto-fire toggle: X (optional)  
- Pause: P  
- Restart (on game over): R

## Run / Build (updated)

Compile:
```bash
javac -d bin -cp . src/game/*.java src/utils/*.java
```

Run:
```bash
java -cp "bin;resources" game.Main
```

(Windows command examples — use the same commands in PowerShell / CMD from project root.)

## Project structure
```
src/
  game/        (game classes: Main, GamePanel, Player, Enemy, Boss, Bullet, BulletPool, PowerUp*, Explosion, EnemyManager)
  utils/       (ResourceLoader, SoundManager, ScoreManager, SaveManager)
resources/     (images, sounds)
bin/           (compiled classes after javac)
README.md
run.bat
highscore.txt
```

## Troubleshooting (bullets / input)
- Ensure `BulletPool` is constructed before `Player` in `GamePanel`.
- Verify GamePanel updates/draws bullets each frame: call `bulletPool.updateAll()` and draw `bulletPool.activeBullets()`.
- Confirm key handlers set firing state (hold Z/SPACE); consider forwarding a `firing` boolean from GamePanel to Player each update.
- Check `Bullet.activate()` sets `active = true` and `BulletPool.obtainBullet()` returns an inactive bullet.

## Features & Notes
- Wave-based enemy manager with enemy variants and a final Boss with multiple attack patterns.  
- Object pool for bullets to reduce GC and maintain performance.  
- Three power-ups: Laser, Shield, Orb (multi-shot).  
- Score persistence via `highscore.txt`.

## License
Open source — add attribution for any third-party assets used.