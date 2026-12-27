# ML compiler

A compiler, written in Python, that takes a trained neural network and writes a C program that runs it. The finished program needs no machine learning library. The code is [on GitHub](https://github.com/mohammadrahim27/Drone-).

## How it works

It reads a model saved in the `ONNX` format, merges steps that can run together, plans where each piece of memory goes, and writes C tuned to the processor it will run on.

## Results

On a small network that reads handwritten digits, it gave the same answers as ONNX Runtime, Microsoft's engine for running models, on all 10,000 test images. It took 11.8 microseconds per image on one core, against 22.4.

MobileNetV2 is a much larger network, and there ONNX Runtime is still ahead on one core: 6.6 milliseconds against 11.8.

## Get the code

The compiler is in the `compiler` folder.

$ git clone https://github.com/mohammadrahim27/Drone-.git
