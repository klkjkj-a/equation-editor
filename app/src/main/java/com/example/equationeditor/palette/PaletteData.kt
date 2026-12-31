package com.example.equationeditor.palette

import androidx.annotation.StringRes
import com.example.equationeditor.R

/**
 * A palette button: the LaTeX snippet it inserts, and either a symbolic
 * [label] or a localized [labelRes]. A '#' inside [latex] marks the cursor
 * position after insertion.
 */
data class PaletteEntry(
    val label: String = "",
    val latex: String,
    @StringRes val labelRes: Int = 0
)

data class PaletteCategory(
    @StringRes val titleRes: Int,
    val entries: List<PaletteEntry>
)

object PaletteData {

    private fun fn(name: String) = PaletteEntry(name, "\\$name #")

    private fun gl(name: String, glyph: String) = PaletteEntry(glyph, "\\$name ")

    private fun color(name: String, @StringRes labelRes: Int) =
        PaletteEntry(latex = "\\color{$name}{#}", labelRes = labelRes)

    private fun struct(@StringRes labelRes: Int, latex: String) =
        PaletteEntry(latex = latex, labelRes = labelRes)

    private val functions = listOf(
        fn("ln"), fn("log"), fn("exp"), fn("lg"),
        fn("sin"), fn("cos"), fn("tan"), fn("csc"), fn("sec"), fn("cot"),
        fn("sinh"), fn("cosh"), fn("tanh"), fn("coth"),
        fn("arcsin"), fn("arccos"), fn("arctan"),
        PaletteEntry("arccsc", "\\operatorname{arccsc} #"),
        PaletteEntry("arcsec", "\\operatorname{arcsec} #"),
        PaletteEntry("arccot", "\\operatorname{arccot} #"),
        PaletteEntry("argsinh", "\\operatorname{argsinh} #"),
        PaletteEntry("argcosh", "\\operatorname{argcosh} #"),
        PaletteEntry("argtanh", "\\operatorname{argtanh} #")
    )

    private val functions2 = listOf(
        PaletteEntry("limit", "\\lim_{#}"),
        PaletteEntry("lim inf", "\\liminf #"),
        PaletteEntry("lim sup", "\\limsup #"),
        fn("max"), fn("min"), fn("arg"), fn("det"), fn("dim"),
        fn("gcd"), fn("hom"), fn("ker"), fn("Pr"), fn("inf"), fn("sup")
    )

    private val greekLetters = listOf(
        gl("alpha", "α"), gl("beta", "β"), gl("gamma", "γ"), gl("delta", "δ"),
        gl("epsilon", "ϵ"), gl("varepsilon", "ε"), gl("zeta", "ζ"), gl("eta", "η"),
        gl("theta", "θ"), gl("vartheta", "ϑ"), gl("iota", "ι"), gl("kappa", "κ"),
        gl("lambda", "λ"), gl("mu", "μ"), gl("nu", "ν"), gl("xi", "ξ"),
        gl("pi", "π"), gl("varpi", "ϖ"), gl("rho", "ρ"), gl("varrho", "ϱ"),
        gl("sigma", "σ"), gl("varsigma", "ς"), gl("tau", "τ"), gl("upsilon", "υ"),
        gl("phi", "ϕ"), gl("varphi", "φ"), gl("chi", "χ"), gl("psi", "ψ"),
        gl("omega", "ω"),
        gl("Alpha", "Α"), gl("Beta", "Β"), gl("Gamma", "Γ"), gl("Delta", "Δ"),
        gl("Zeta", "Ζ"), gl("Eta", "Η"), gl("Theta", "Θ"), gl("Iota", "Ι"),
        gl("Kappa", "Κ"), gl("Lambda", "Λ"), gl("Mu", "Μ"), gl("Nu", "Ν"),
        gl("Xi", "Ξ"), gl("Pi", "Π"), gl("Rho", "Ρ"), gl("Sigma", "Σ"),
        gl("Tau", "Τ"), gl("Upsilon", "Υ"), gl("Phi", "Φ"), gl("Chi", "Χ"),
        gl("Psi", "Ψ"), gl("Omega", "Ω")
    )

    private val operators = listOf(
        PaletteEntry("+", "+ "), PaletteEntry("-", "- "), PaletteEntry("=", "= "),
        PaletteEntry("<", "< "), PaletteEntry(">", "> "),
        PaletteEntry("±", "\\pm "), PaletteEntry("∓", "\\mp "),
        PaletteEntry("×", "\\times "), PaletteEntry("÷", "\\div "),
        PaletteEntry("·", "\\cdot "), PaletteEntry("⋯", "\\cdots "),
        PaletteEntry("…", "\\dots "), PaletteEntry("∗", "\\ast "),
        PaletteEntry("∘", "\\circ "), PaletteEntry("•", "\\bullet "),
        PaletteEntry("≤", "\\leq "), PaletteEntry("≥", "\\geq "),
        PaletteEntry("≠", "\\neq "), PaletteEntry("≈", "\\approx "),
        PaletteEntry("≡", "\\equiv "), PaletteEntry("∼", "\\sim "),
        PaletteEntry("≃", "\\simeq "), PaletteEntry("∝", "\\propto "),
        PaletteEntry("∈", "\\in "), PaletteEntry("∉", "\\notin "),
        PaletteEntry("∋", "\\ni "), PaletteEntry("⊂", "\\subset "),
        PaletteEntry("⊃", "\\supset "), PaletteEntry("⊆", "\\subseteq "),
        PaletteEntry("⊇", "\\supseteq "),
        PaletteEntry("⊊", "\\subsetneq "), PaletteEntry("⊋", "\\supsetneq "),
        PaletteEntry("⊈", "\\nsubseteq "), PaletteEntry("⊉", "\\nsupseteq "),
        PaletteEntry("∩", "\\cap "), PaletteEntry("∪", "\\cup "),
        PaletteEntry("∁", "\\complement "), PaletteEntry("∖", "\\setminus "),
        PaletteEntry("⋂", "\\bigcap "), PaletteEntry("⋃", "\\bigcup "),
        PaletteEntry("∞", "\\infty "), PaletteEntry("∂", "\\partial "),
        PaletteEntry("∇", "\\nabla "), PaletteEntry("∀", "\\forall "),
        PaletteEntry("∃", "\\exists "), PaletteEntry("∄", "\\nexists "),
        PaletteEntry("∅", "\\emptyset "),
        PaletteEntry("∧", "\\wedge "), PaletteEntry("∨", "\\vee "),
        PaletteEntry("¬", "\\neg "), PaletteEntry("⊕", "\\oplus "),
        PaletteEntry("⊗", "\\otimes "), PaletteEntry("∴", "\\therefore "),
        PaletteEntry("∵", "\\because "),
        PaletteEntry("⊥", "\\perp "), PaletteEntry("∥", "\\parallel "),
        PaletteEntry("∠", "\\angle "), PaletteEntry("≅", "\\cong ")
    )

    private val arrows = listOf(
        PaletteEntry("←", "\\leftarrow "), PaletteEntry("→", "\\rightarrow "),
        PaletteEntry("↔", "\\leftrightarrow "), PaletteEntry("⇐", "\\Leftarrow "),
        PaletteEntry("⇒", "\\Rightarrow "), PaletteEntry("⇔", "\\Leftrightarrow "),
        PaletteEntry("↑", "\\uparrow "), PaletteEntry("↓", "\\downarrow "),
        PaletteEntry("↕", "\\updownarrow "), PaletteEntry("↦", "\\mapsto "),
        PaletteEntry("⟼", "\\longmapsto "), PaletteEntry("⟶", "\\longrightarrow "),
        PaletteEntry("⟹", "\\Longrightarrow ")
    )

    private val brackets = listOf(
        PaletteEntry("( )", "\\left( # \\right)"),
        PaletteEntry("[ ]", "\\left[ # \\right]"),
        PaletteEntry("{ }", "\\left\\{ # \\right\\}"),
        PaletteEntry("| |", "\\left| # \\right|"),
        PaletteEntry("‖ ‖", "\\left\\| # \\right\\|"),
        PaletteEntry("⌊ ⌋", "\\left\\lfloor # \\right\\rfloor"),
        PaletteEntry("⌈ ⌉", "\\left\\lceil # \\right\\rceil"),
        PaletteEntry("⟨ ⟩", "\\left\\langle # \\right\\rangle")
    )

    private val structures = listOf(
        struct(R.string.struct_frac, "\\frac{#}{}"),
        struct(R.string.struct_sqrt, "\\sqrt{#}"),
        struct(R.string.struct_nthroot, "\\sqrt[n]{#}"),
        struct(R.string.struct_sup, "^{#}"),
        struct(R.string.struct_sub, "_{#}"),
        struct(R.string.struct_sum, "\\sum_{#}^{}"),
        struct(R.string.struct_prod, "\\prod_{#}^{}"),
        struct(R.string.struct_int, "\\int_{#}^{}"),
        struct(R.string.struct_iint, "\\iint_{#}^{}"),
        struct(R.string.struct_oint, "\\oint_{#}^{}"),
        struct(R.string.struct_oiint, "\\oiint_{#}^{}"),
        struct(R.string.struct_limit, "\\lim_{#}"),
        struct(R.string.struct_matrix, "\\begin{pmatrix} a & b \\\\ c & d \\end{pmatrix}"),
        struct(R.string.struct_cases, "\\begin{cases} # \\end{cases}"),
        struct(R.string.struct_aligned, "\\begin{aligned} # \\end{aligned}"),
        struct(R.string.struct_text, "\\text{#}"),
        struct(R.string.struct_space, "\\quad "),
        struct(R.string.struct_newline, " \\\\ ")
    )

    private val colors = listOf(
        color("red", R.string.color_red), color("green", R.string.color_green),
        color("blue", R.string.color_blue), color("yellow", R.string.color_yellow),
        color("cyan", R.string.color_cyan), color("magenta", R.string.color_magenta),
        color("teal", R.string.color_teal), color("purple", R.string.color_purple),
        color("darkblue", R.string.color_darkblue), color("darkred", R.string.color_darkred),
        color("orange", R.string.color_orange), color("darkorange", R.string.color_darkorange),
        color("pink", R.string.color_pink), color("darkgreen", R.string.color_darkgreen),
        color("orchid", R.string.color_orchid)
    )

    private fun size(name: String) = PaletteEntry(name, "{\\$name #}")

    private val sizes = listOf(
        size("Huge"), size("huge"), size("Large"), size("large"),
        size("normalsize"), size("small"), size("tiny")
    )

    private fun font(name: String) = PaletteEntry(name, "\\$name{#}")

    private val fonts = listOf(
        font("mathrm"), font("mathit"), font("mathbf"), font("boldsymbol"),
        font("mathbb"), font("mathcal"), font("mathscr"), font("mathfrak")
    )

    val categories: List<PaletteCategory> = listOf(
        PaletteCategory(R.string.cat_functions, functions),
        PaletteCategory(R.string.cat_functions2, functions2),
        PaletteCategory(R.string.cat_greek, greekLetters),
        PaletteCategory(R.string.cat_operators, operators),
        PaletteCategory(R.string.cat_arrows, arrows),
        PaletteCategory(R.string.cat_brackets, brackets),
        PaletteCategory(R.string.cat_structures, structures),
        PaletteCategory(R.string.cat_colors, colors),
        PaletteCategory(R.string.cat_fonts, fonts),
        PaletteCategory(R.string.cat_sizes, sizes)
    )
}
