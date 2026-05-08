# 2048

A fully playable implementation of 2048 built in Java for a data structures 
class at UC Berkeley.


## How it works

The board is represented as a 2D tile array with a viewing perspective system 
— instead of writing separate logic for each direction, the board rotates its 
perspective so every tilt can be implemented as "move north." That kept the 
tilt logic clean and direction-agnostic.

Game over is checked two ways: either a 2048 tile exists, or no valid moves 
remain (no empty spaces and no two adjacent tiles share a value).

The GUI handles tile animations, including smooth movement and a bloom effect 
when tiles merge.
