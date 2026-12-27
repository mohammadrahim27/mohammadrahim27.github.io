# Steel strength

Given what a steel is made of, how much stress can it take before it stays bent? I compared three models on 312 alloys to find out. The code is [on GitHub](https://github.com/mohammadrahim27/Steel-ML-Model), in Python with PyTorch and scikit-learn.

## Results

A random forest did best, with a typical error of about 90 megapascals. Always guessing the average steel is off by about 230. The neural network came second.

The plain ingredient list worked better than 132 calculated chemical properties. Titanium and carbon mattered most.

## Try it

The data downloads by itself the first time.

$ git clone https://github.com/mohammadrahim27/Steel-ML-Model.git
$ pip install -r requirements.txt
$ pip install -e .
$ python scripts/benchmark.py --quick
