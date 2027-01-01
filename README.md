# Modular Thaumaturge

This mod adds [[MMCR]Modular Machinery: Community Refoxed](https://www.curseforge.com/minecraft/mc-mods/modular-machinery-community-refoxed) compatibility for [Thaumaturge](https://www.curseforge.com/minecraft/mc-mods/thaumaturge).

Essentia, Vis and Flux can now be used as machine ingredients — consume or produce them as MMCR recipe requirements alongside items and fluids.

---

## Example Machines:

Register each machine in a `startup_scripts` file, then give it a multiblock structure and recipes in `server_scripts`.

### Big Crucible (essentia + item input)

`startup_scripts/big_crucible.js`

```js
MMCREvents.startup(event => {
    const builder = event
        .createMachine("example:big_crucible")
        .recipePool("example:crucible")
        .displayNameKey("machine.example.big_crucible")
        .appearance("mmcr:base_casing")

    builder.register()
})
```

`server_scripts/big_crucible.js`

```js
MMCREvents.server(event => {
    const api = event.getAPI()
    event.createStructure("example:big_crucible")
        .pattern("AXA", "XBX", "AXA")
        .pattern("XDX", "E F", "XBX")
        .pattern("AXA", "XCX", "AGA")
        .set('X', api.block('modularthaumaturge:alchemical_casing'))
        .set('A', api.block('mmcr:basic_casing'))
        .set('B', api.block('mmcr:vent'))
        .set('D', api.state('mmcr:combustion_chamber[lit=false]'))
        .set('E', api.block('mmcr:item_input_bus_tiny'))
        .set('F', api.block('mmcr:item_output_bus_tiny'))
        .set('G', api.anyOfEssentiaInput())
        .controller('C')
        .build()
})

ServerEvents.recipes(event => {
    event.custom({
        type: 'mmcr:machine_recipe',
        recipe_pool: 'example:crucible',
        tick_time: 200,
        requirements: [
            {
                type: 'thaumaturge:essentia',
                io: 'input',
                aspects: [
                    {aspect: 'thaumaturge:ignis', amount: 1}
                ]
            },
            {
                type: 'minecraft:item',
                io: 'input',
                item: 'minecraft:iron_ingot',
                count: 1
            },
            {
                type: 'minecraft:item',
                io: 'output',
                stack: {id: 'minecraft:gold_ingot', count: 1}
            }
        ]
    }).id('example:big_crucible')
})
```

### Flux Cleaner (flux input, vis output)

`startup_scripts/flux_cleaner.js`

```js
MMCREvents.startup(event => {
    const builder = event
        .createMachine("example:flux_cleaner")
        .recipePool("example:flux_cleaner")
        .displayNameKey("machine.example.flux_cleaner")
        .appearance("mmcr:base_casing")

    builder.register()
})
```

`server_scripts/flux_cleaner.js`

```js
MMCREvents.server(event => {
    const api = event.getAPI()
    event.createStructure("example:flux_cleaner")
        .pattern("X", "C", "A")
        .set('X', api.anyOfFluxInput())
        .set('A', api.anyOfVisOutput())
        .controller('C')
        .build()
})

ServerEvents.recipes(event => {
    event.custom({
        type: 'mmcr:machine_recipe',
        recipe_pool: 'example:flux_cleaner',
        tick_time: 2000,
        requirements: [
            {
                type: 'thaumaturge:flux',
                io: 'input',
                amount: 1
            },
            {
                type: 'thaumaturge:vis',
                io: 'output',
                amount: 1
            }
        ]
    }).id('example:flux_cleaner')
})
```

---

## • Requirement Formats:

| Type                   | Fields                                                          | Description                                                         |
|------------------------|-----------------------------------------------------------------|---------------------------------------------------------------------|
| `thaumaturge:essentia` | `io`, `aspects: [{ aspect, amount }]`                           | Transfers essentia with adjacent containers through essentia buses. |
| `thaumaturge:vis`      | `io`, `amount`, `chunk_range`, `min_per_chunk`, `max_per_chunk` | Consumes or produces vis in nearby chunks.                          |
| `thaumaturge:flux`     | `io`, `amount`, `chunk_range`, `min_per_chunk`, `max_per_chunk` | Consumes or produces flux in nearby chunks.                         |

`io` accepts `input` or `output` and defaults to `input`.

---

## Credits & Licenses

- Based on the HowXu's [[MMCR]Modular Machinery: Community Refoxed](https://www.curseforge.com/minecraft/mc-mods/modular-machinery-community-refoxed) mod: [GPL-3.0 license](https://github.com/Nibelungorum/ModularMachinery-Community-Refoxed?tab=GPL-3.0-1-ov-file).
- Referenced the Alecsio's [[MMCEA]Modular Machinery Community Edition: Addons](https://www.curseforge.com/minecraft/mc-mods/modular-machinery-community-edition-addons) mod: [GPL-3.0 license](https://github.com/Alecsioo/MMCE-Addons?tab=GPL-3.0-1-ov-file).
