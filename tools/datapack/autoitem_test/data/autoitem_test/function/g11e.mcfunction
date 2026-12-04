# G11e Q one from a stack: no refill
function autoitem_test:_reset
item replace entity @s hotbar.0 with minecraft:cobblestone 10
item replace entity @s inventory.0 with minecraft:cobblestone 64
tellraw @s {"text": "G11e Q one from a stack: no refill", "color": "gold"}
tellraw @s {"text": "With drop: true, press Q once with slot 1 selected. Check right away, before you pick the item back up.", "color": "white"}
function autoitem_test:_check_hint {id:"g11e"}
