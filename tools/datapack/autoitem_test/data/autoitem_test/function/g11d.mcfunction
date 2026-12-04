# G11d Ctrl+Q whole stack (needs drop: true)
function autoitem_test:_reset
item replace entity @s hotbar.0 with minecraft:torch 40
item replace entity @s inventory.0 with minecraft:torch 64
tellraw @s {"text": "G11d Ctrl+Q whole stack (needs drop: true)", "color": "gold"}
tellraw @s {"text": "With drop: true, drop the whole stack (Ctrl+Q; Cmd+Q on a Mac) with slot 1 selected.", "color": "white"}
function autoitem_test:_check_hint {id:"g11d"}
