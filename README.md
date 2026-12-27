# Mohammad Rahim

My personal website, made with HTML, CSS and JavaScript. A small Java program turns the text into pages.

| Where | What |
|---|---|
| `content/menu.txt` | The menu, and the cards on the front page |
| `content/*.md` | The text of each page |
| `src/` | Page layout, design and scripts |
| `Build.java` | Puts it together in `docs/`, which is the finished site |

## Change something

Edit a file in `content/`, then run this with Java 17 or newer and open `docs/index.html`:

```bash
java Build.java
```

On GitHub the site comes from **Settings > Pages > Deploy from a branch > `main`, folder `/docs`**.
