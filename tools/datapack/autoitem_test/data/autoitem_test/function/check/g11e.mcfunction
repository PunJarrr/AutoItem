# Check for G11e Q one from a stack: no refill
scoreboard objectives add autoitem_test dummy
scoreboard players set #ok autoitem_test 1
execute store result score #n0 autoitem_test if items entity @s container.* minecraft:cobblestone
execute unless score #n0 autoitem_test matches 73 run scoreboard players set #ok autoitem_test 0
execute if score #ok autoitem_test matches 1 run tellraw @s {"text": "PASS: G11e Q one from a stack: no refill", "color": "green"}
execute if score #ok autoitem_test matches 0 run tellraw @s {"text": "FAIL: G11e Q one from a stack: no refill (tell Claude what's in the slots)", "color": "red"}
execute if score #ok autoitem_test matches 0 run tellraw @s ["", {"text": "  cobblestone: ", "color": "gray"}, {"score": {"name": "#n0", "objective": "autoitem_test"}, "color": "white"}, {"text": " (expected 73)", "color": "gray"}]
