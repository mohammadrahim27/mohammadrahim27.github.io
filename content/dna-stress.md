# DNA and stress

A small transformer that reads DNA six letters at a time and guesses what a bacterium is up against: heat, toxins, salt or oxygen damage. The code is [on GitHub](https://github.com/mohammadrahim27/dna-stress-transformer), in Python with PyTorch.

## What it can't do yet

It has only learned from made-up sequences, so it can't tell you anything about real bacteria yet.

## Try it

The first script runs a simpler model for comparison. The second trains the transformer.

$ git clone https://github.com/mohammadrahim27/dna-stress-transformer.git
$ pip install -r requirements.txt
$ python scripts/evaluate_baseline.py
$ python scripts/train_ai_model.py --quick
