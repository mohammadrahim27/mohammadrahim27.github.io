# Mohammad Rahim

My personal website: https://mohammadrahim27.github.io

It's made with HTML, CSS and JavaScript. A small Java program turns the text into pages.

| Where | What |
|---|---|
| `content/menu.txt` | The menu, and the cards on the front page |
| `content/*.md` | The text of each page |
| `content/page.html` | The layout every page shares |
| `styles.css`, `main.js` | Design and scripts |
| `Build.java` | Writes the `.html` pages and `pages.js`, so don't edit those by hand |

## Change something

Edit a file in `content/`, then run this with Java 17 or newer and open `index.html`:

```bash
java Build.java
```
