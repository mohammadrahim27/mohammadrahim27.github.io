# Asteroid orbit

Three telescope observations are enough to work out where an asteroid is going. This does the whole calculation in Python, from the raw images to the finished orbit. It grew out of my research at the Summer Science Program, and the code is [on GitHub](https://github.com/mohammadrahim27/asteroid-orbit-determination).

## How it works

It finds the asteroid's position in each image, then uses the method of Gauss to turn three positions into an orbit. To see how far off the answer could be, it repeats the calculation over 500,000 times with small errors added.

## Result

The asteroid is in the main belt, about 2.5 times as far from the Sun as Earth is, on a tilted, slightly stretched path.

## Try it

The demo works right away, with no telescope data needed.

$ git clone https://github.com/mohammadrahim27/asteroid-orbit-determination.git
$ pip install -r requirements.txt
$ python scripts/demo.py
