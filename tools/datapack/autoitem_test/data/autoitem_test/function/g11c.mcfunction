# G11c drop last item (needs drop: true)
function autoitem_test:_reset
item replace entity @s hotbar.0 with minecraft:cobblestone 1
item replace entity @s inventory.0 with minecraft:cobblestone 64
tellraw @s {"text": "G11c drop last item (needs drop: true)", "color": "gold"}
tellraw @s {"text": "Set drop: true in plugins/AutoItem/config.yml and /autoitem reload first. Then press Q with slot 1 selected.", "color": "white"}
function autoitem_test:_check_hint {id:"g11c"}
