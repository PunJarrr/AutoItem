# G11f drop from the inventory screen: no refill
function autoitem_test:_reset
item replace entity @s hotbar.0 with minecraft:cobblestone 1
item replace entity @s inventory.0 with minecraft:cobblestone 64
tellraw @s {"text": "G11f drop from the inventory screen: no refill", "color": "gold"}
tellraw @s {"text": "With drop: true, open your inventory (E), hover slot 1 of the hotbar row and press Q. Close it and check right away.", "color": "white"}
function autoitem_test:_check_hint {id:"g11f"}
