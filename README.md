# Sigmar's Garden Solver

This repository contains a Java solver to Sigmar's Garden, a mini-game present in [Opus Magnum](https://store.steampowered.com/app/558990/Opus_Magnum).

## Usage

Once cloned, go into the repository's folder, and run
```shell
mvn clean install

cd target

java -jar <jar_name.jar> [--moves | --images] <grid data>
```

## Options
If no options other than the grid data is provided, the program will just print whether the grid is solvable.

If the `--moves` option is provided, the moves will be saved in a file named `moves.txt`. Its format is a move by line, where a move is defined as 
```text
<X1>,<Y1>;<X2>;<Y2>
```
Where X1, Y1 and X2, Y2 are the coordinates of the marbles to click (potentially the same for the Gold marble). The coordinates system used is the `odd-r` as defined [here](https://www.redblobgames.com/grids/hexagons/). See example in [moves.txt](moves.txt).

If the `--images` option is provided, the program will create images in a folder named `images` representing the game state as the beginning and after every move. The files are numbered from `00.png` up. See examples starting up from [00.png](images/00.png).

## Input grid data format
The expected input to the program representing the game grid has a very specific format : rows are separated by `;`, and each row is composed of `,`-separated names of elements. The only valid names are those of [this enum](src/main/java/org/charon/models/Element.java) elements. If a cell is empty, an `X` is used instead.

Just as for the moves coordinates system, `(0, 0)` is the top-left corner, and elements are expected in left-to-right then top-to-bottom direction.

### Example

[The input](exampleGridData.txt) (line-breaks added for readability)
```text
X,X,WATER,WATER,X,X,X,X,X,X,X;
X,X,IRON,AIR,AIR,X,X,X,EARTH,X,X;
X,SILVER,X,QUICKSILVER,EARTH,X,X,WATER,VITAE,X,X;
X,QUICKSILVER,X,EARTH,VITAE,EARTH,QUICKSILVER,AIR,X,MORS,X;
COPPER,VITAE,AIR,MORS,WATER,X,MORS,SALT,X,FIRE,X;
X,X,X,SALT,X,GOLD,FIRE,FIRE,TIN,FIRE,QUICKSILVER;
X,X,X,SALT,WATER,X,VITAE,LEAD,EARTH,AIR,X;
X,X,X,SALT,QUICKSILVER,EARTH,WATER,X,X,X,X;
X,X,FIRE,EARTH,AIR,EARTH,X,X,X,X,X;
X,X,FIRE,AIR,X,X,WATER,X,X,X,X;
X,X,MORS,WATER,FIRE,AIR,FIRE,X,X,X,X
```
corresponds to the grid
![Grid](images/00.png)
