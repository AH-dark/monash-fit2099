# Design rationale LaTeX sources

Each requirement has two LaTeX files:

- `REQn/DesignRationale.tex` is the standalone compilation entry point.
- Each standalone entry point defines its requirement topic, author and date. REQ1 is by Teresa Hung, REQ2 by Haoran Qin, REQ3 by Yenn Hui Yan, and REQ4 by Ahmad Jamal Shah. REQ5's author remains to be supplied.
- `REQn/DesignRationaleContent.tex` contains the chapter text and inline explanatory figures, ready to import into a combined document.

`RationalePreamble.tex` supplies the shared packages and formatting. Keep it beside the requirement directories. Existing rationale PDFs and supplied diagrams remain unchanged. `REQ1/RationaleFigure-000.png` and the three `REQ3/RationaleFigure-*.png` images preserve the figures already embedded by their authors in the original PDFs. Additional full UML and sequence diagrams are not included in either standalone or combined rationale PDFs.

REQ5 has UML and sequence diagrams but no supplied rationale. Its content file contains an explicit draft notice; replace that notice with the actual rationale before submission. All figures use the `float` package with `[H]` placement.

## Compile one requirement

Run from its requirement directory, for example:

```sh
cd docs/design/assignment2/REQ1
tectonic --outdir /tmp/fit2099-req1-preview DesignRationale.tex
```

Create the output directory first with `mkdir -p /tmp/fit2099-req1-preview`. The separate output directory avoids replacing an existing source PDF, particularly `REQ2/DesignRationale.pdf`.

## Compile the combined document

`main.tex` imports all five chapters and their original inline figures, with a cover page and table of contents. Run from `docs/design/assignment2`:

```sh
tectonic main.tex
```

This produces `main.pdf`, the single combined document. Complete the REQ5 rationale and author before submission.

## Customise the combined document

Edit the existing `main.tex` or create another entry point beside `RationalePreamble.tex`. Import the content files rather than the standalone entry points, and compile from that directory. `\import` resolves each chapter's images relative to its own requirement directory.

```latex
\documentclass[12pt,a4paper]{article}
\input{RationalePreamble.tex}

\title{FIT2099 Assignment 2\\Design Rationale}
\author{Your group}
\date{October 2026}

\begin{document}
\maketitle
\clearpage
\tableofcontents
\clearpage
\import{REQ1/}{DesignRationaleContent.tex}
\clearpage
\import{REQ2/}{DesignRationaleContent.tex}
\clearpage
\import{REQ3/}{DesignRationaleContent.tex}
\clearpage
\import{REQ4/}{DesignRationaleContent.tex}
\clearpage
\import{REQ5/}{DesignRationaleContent.tex}
\end{document}
```

Edit the combined title and authors and complete REQ5 before generating the final PDF. Submit the single combined PDF according to the assignment submission instructions.
