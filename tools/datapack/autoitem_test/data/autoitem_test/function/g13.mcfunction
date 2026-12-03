# G13 refill sound
function autoitem_test:_reset
item replace entity @s hotbar.0 with minecraft:cobblestone 1
item replace entity @s inventory.0 with minecraft:cobblestone 64
tellraw @s {"text": "G13 refill sound", "color": "gold"}
tellraw @s {"text": "Place the cobblestone: a quiet pickup sound, and \"(i) Auto item in action!\" on the action bar.", "color": "white"}
