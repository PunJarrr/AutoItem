# G3b last potion, holding right-click
function autoitem_test:_reset
item replace entity @s hotbar.0 with minecraft:potion[minecraft:potion_contents={potion:"minecraft:swiftness"}] 1
item replace entity @s inventory.0 with minecraft:potion[minecraft:potion_contents={potion:"minecraft:swiftness"}] 1
item replace entity @s inventory.1 with minecraft:potion[minecraft:potion_contents={potion:"minecraft:slowness"}] 1
tellraw @s {"text": "G3b last potion, holding right-click", "color": "gold"}
tellraw @s {"text": "Drink the Swiftness potion by holding right-click, aimed at the sky, and keep holding a moment after. Only the identical Swiftness potion may refill it.", "color": "white"}
function autoitem_test:_check_hint {id:"g3b"}
