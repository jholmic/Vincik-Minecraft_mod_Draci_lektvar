# Fire Dragon 🐉🔥

A new mob built from the Ender Dragon, using our own model and texture
(`FIREDRAGON.bbmodel`). Its ground fire is **green** instead of purple.

## How to get one

| What | How |
|---|---|
| Wild (angry) dragon | **Fire Dragon Spawn Egg** in the creative **Spawn Eggs** tab |
| Baby (friendly) dragon | Throw a **Fire Dragon Egg** (red and orange, like a chicken egg) |
| More Fire Dragon Eggs | Creative Spawn Eggs tab, or defeat a wild Fire Dragon (it drops 1 egg) |

Fire Dragons don't spawn in the world by themselves (yet).

## Wild Fire Dragon

- **200 health**, the same as the Ender Dragon.
- **Bite: 12 damage**. The Ender Dragon bites for 10, so this one is a bit stronger.
- It attacks players on sight and flies after them.
- From further away it spits a **green fireball**. Where the fireball lands, green fire spreads
  over the ground (radius 3 → 6 blocks, lasting 15 seconds). Standing in it costs
  **3.5 health every half second**. Green fire burns wooden blocks beneath it after about five seconds,
  without dropping the wood, when the world's fire-spread rule allows it.
- It never takes fall damage and fire doesn't hurt it.

## Raising a baby

1. Throw a Fire Dragon Egg. A baby hatches, **1/10 the size** of a grown dragon,
   and it belongs to whoever threw the egg.
2. Feed it **any meat** (raw or cooked beef, pork, chicken, mutton, rabbit, rotten flesh…).
   Each piece heals it and makes it grow **2.5 %**. A message shows how big it is.
   **40 pieces of meat** make it fully grown.
3. It follows you, and it fights whatever hurts you and whatever you attack.
   It never attacks its owner, and its green fire doesn't hurt its owner either.
4. **Sneak + right-click** with an empty hand: it sits and lands, or gets up again.
5. From **50 % size**:
   - it starts spitting green fireballs;
   - you can right-click it with a **saddle**.
6. Once it has a saddle, right-click it with an empty hand to **ride** it:
   - look where you want to fly, and press **W** to go forward at up to **75 blocks per second**;
   - press **Space** to fly up;
   - press **H** to shoot a fireball in the direction you are looking (once per second);
   - get off with **Shift**.

If a saddled dragon dies, it drops its saddle.

## Known limits

- The fireball looks like a fire charge, with a green trail.
- The dragon is always flying or hovering. It only lands when told to sit.
- Dragons can't be bred.

## Where the code lives

| What | File |
|---|---|
| Dragon behaviour, growth, riding | `src/main/java/cz/vincik/dracilektvar/entity/FireDragon.java` |
| Green fireball | `.../entity/GreenFireball.java` |
| Green fire on the ground | `.../entity/GreenFireCloud.java` |
| Thrown egg that hatches a baby | `.../entity/ThrownFireDragonEgg.java` |
| Registering the mobs | `.../entity/ModEntities.java` |
| Items (egg, spawn egg) | `.../item/ModItems.java`, `.../item/FireDragonEggItem.java` |
| How it's drawn | `src/client/java/cz/vincik/dracilektvar/client/FireDragonRenderer.java` |
| Dragon texture | `src/main/resources/assets/draci_lektvar/textures/entity/fire_dragon.png` |
| Names (English) | `src/main/resources/assets/draci_lektvar/lang/en_us.json` |
| What it drops | `src/main/resources/data/draci_lektvar/loot_table/entities/fire_dragon.json` |

The numbers are easy to change. They sit at the top of `FireDragon.java`
(`MAX_HEALTH`, `BITE_DAMAGE`, `GROWTH_PER_MEAT`, `RIDE_GROWTH`, `FIRE_GROWTH`) and in
`GreenFireCloud.java` (`DAMAGE_PER_HALF_SECOND`).
