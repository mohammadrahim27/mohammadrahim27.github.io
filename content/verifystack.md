# verifystack

Several AI models often share one small computer, and there isn't always time for all of them. This decides which can wait, and checks that a faster version of a model still gives the right answers. The code is [on GitHub](https://github.com/mohammadrahim27/verifystack), in Python, Rust, C++ and ARM assembly.

## Install

Run this inside the folder you cloned.

$ git clone https://github.com/mohammadrahim27/verifystack.git
$ pip install -e ".[cpu]"

## Try it

The demo builds a sample model, times it on your computer, and looks for the fastest settings that stay correct and finish within 8 milliseconds.

$ verifystack demo --budget-ms 8

## Status

It runs on ordinary computers today. Next is the NVIDIA Jetson, the kind of small computer a drone would carry, where it hasn't been tested yet.
