# kv^2 falloff

[Github](https://github.com/LiesAboveTrust/KV2Falloff) | [Modrinth](https://modrinth.com/mod/kv2falloff)

A lightweight library that adds an attribute that allows to replace air drag from linear to squared, which allows for mods and datapacks that modify gravity to have faster.

## What is it trying to solve?

In Minecraft, if you ever had an experience in low-gravity environments, there is a high likelihood that you've encountered how much air drag is actually affecting your vertical movement. It is a problem since the visual speed of the fall does not always correlate with the actual damage that one might get upon colliding with the ground.

This mod is trying to solve this issue by directly giving the control over the maximum falling speed (terminal velocity) to the modder, as well as making air drag calculations closer to those that are used in real-life physics.



<details>
<summary>For those who like formulas</summary>

In vanilla Minecraft, the drag equation is `force_of_air_drag = kv` where `k` is around `0.02`, and `v` is the vertical speed of the entity.

The real-life drag is approximated with equation `force_of_air_drag ≈ kv^2` where `k` is some known or measured quantity, and `v` is the speed of the object against the gas/fluid.

The mod replaces the Minecraft equation with `kv^2`, but instead of having to play around with `k` variable, the modder can specify the terminal speed that they wish to have. `k` variable is getting set automatically after parsing the `terminal_speed` attribute with help of eldritch differential math equations.

</details>

<details>
<summary>Visual comparison between vanilla's and mod's behavior</summary>

The following graphs are of a player with a terminal velocity equal to `3.92 blocks / tick` and gravity equal to `0.08 blocks / tick^2`. The only difference between the graphs is the air drag: `kv` is the vanilla's drag, while `kv^2` is the mod's.

![Graph showing the velocity of the player after time T](https://cdn.modrinth.com/data/cached_images/acbc0a5a98209c3f00356ea70f2f395b4c139409.png)

</details>

## Important things to note:

- The mod does not do anything on its own. If `terminal_velocity` attribute value is below 0, custom logic does not run.

- Vanilla Minecraft's terminal velocity is 3.92 blocks per tick. It is often a good value when you don't know what terminal velocity you want, you still want the kv^2 logic instead of vanilla's.

- The mod does not replace vanilla Minecraft's fall damage based on distanced traveled, which can cause some visual inconsistencies between how hard the fall seems and how hard it actually is. As a bandage solution, `limit_fall_damage` attribute is added.

- If terminal velocity is set too high, the `player moved too fast!` check can spontaneously stop the player. This happens presumably because of minor connection lags.

- Entities riding entities (players riding boats and minecarts included) **are not affected by the mod**.

- Entities that are using elytras or are submerged in liquids are **not affected by the mod**.

## Why use this instead of implementing it myself?

1. Because it is lightweight, so there is minimal to no overhead.

2. Because it's not as simple as literally replacing `kv` to `kv^2`. Doing so is likely to cause various issues related to entities gaining velocity based on quadratic growth and thus clipping out of reality due to rapid oscillation. Instead, one would need to indulge themselves in differential equations, which was already done by the mod.

## How do i use this in my mod?

1. Find the needed version of the library that you want to use on [Modrinth](https://modrinth.com/mod/kv2falloff/versions).
2. Open version and scroll down until you find `Developer infornation`.
3. Follow Modrinth's guide.
4. (Optional but recommended) Instead of using `implementation "maven.modrinth:blah:blah"` use `implementation include("maven.modrinth:blah:blah")` to include the library in your mod so players do need to download the library separately.

The `build.gradle` should look something like this:

```gradle
repositories {
    exclusiveContent {
        forRepository {
            maven {
                name = "Modrinth"
                url = "https://api.modrinth.com/maven"
            }
        }
        // forRepositories(fg.repository) // Uncomment when using ForgeGradle
        filter {
            includeGroup "maven.modrinth"
        }
    }
}

dependencies {
    implementation include("maven.modrinth:<id1>:<id2>")
}

```

To use the attributes in code:
```java
public void exampleTickMixin(LivingEntity living) {
  AttributeInstance tv = living.getAttribute(KV2Falloff.TERMINAL_VELOCITY);
  AttributeInstance lfd = living.getAttribute(KV2Falloff.LIMIT_FALL_DAMAGE);

  // [ append the needed modifiers ]
}
```

## How do i use this in my mod, but without having to add it as a dependency?

If for some reason you must not have a dependency in your project, you can do this as said below, but **it is heavily discouraged**. The library still must be in the players mods folder in order for this to work.

```java
public static Holder.@Nullable Reference<Attribute> TERMINAL_VEL = null;
public static Holder.@Nullable Reference<Attribute> LIMIT_FALLDAM = null;

@Override
public void onInitialize() {
    // Register an event to find the attribute
    RegistryEntryAddedCallback.allEntries(BuiltInRegistries.ATTRIBUTE, it -> {
        // Find the needed attributes and store references to them.
        if (it.is(Identifier.fromNamespaceAndPath("kv2falloff", "terminal_velocity"))) {
            TERMINAL_VEL = it;
        }
        else if (it.is(Identifier.fromNamespaceAndPath("kv2falloff", "limit_fall_damage"))) {
            LIMIT_FALLDAM = it;
        }
    });
}
```
Again: **don't do this** unless you are required to.