# Check for G3b last potion, holding right-click
scoreboard objectives add autoitem_test dummy
scoreboard players set #ok autoitem_test 1
execute unless items entity @s hotbar.0 minecraft:potion[minecraft:potion_contents={potion:"minecraft:swiftness"}] run scoreboard players set #ok autoitem_test 0
execute unless items entity @s inventory.0 minecraft:glass_bottle run scoreboard players set #ok autoitem_test 0
execute unless items entity @s inventory.1 minecraft:potion run scoreboard players set #ok autoitem_test 0
execute if score #ok autoitem_test matches 1 run tellraw @s {"text": "PASS: G3b last potion, holding right-click", "color": "green"}
execute if score #ok autoitem_test matches 0 run tellraw @s {"text": "FAIL: G3b last potion, holding right-click (tell Claude what's in the slots)", "color": "red"}
execute if score #ok autoitem_test matches 0 run tellraw @s ["", {"text": "  hotbar.0: ", "color": "gray"}, {"nbt": "Inventory[{Slot:0b}]", "entity": "@s", "color": "white"}]
execute if score #ok autoitem_test matches 0 run tellraw @s ["", {"text": "  inventory.0: ", "color": "gray"}, {"nbt": "Inventory[{Slot:9b}]", "entity": "@s", "color": "white"}]
execute if score #ok autoitem_test matches 0 run tellraw @s ["", {"text": "  inventory.1: ", "color": "gray"}, {"nbt": "Inventory[{Slot:10b}]", "entity": "@s", "color": "white"}]
