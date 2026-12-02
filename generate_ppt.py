#!/usr/bin/env python3
"""
Reusable PPTX generator for the ZERO HUNTER (Longest Zero-Sum Subarray Game) project.
Generates a 10-slide 16:9 widescreen presentation with consistent cartoon-inspired branding.
"""

from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE

# ── Theme Palette (aligned with util/Theme.java) ────────────────────────────
BG_DARK      = RGBColor(30,  20,  60)
BG_CREAM     = RGBColor(255, 248, 225)
CARD_WHITE   = RGBColor(255, 255, 255)
YELLOW       = RGBColor(255, 214,  10)
ORANGE       = RGBColor(255, 140,   0)
PURPLE       = RGBColor(130,  60, 210)
BLUE         = RGBColor( 50, 120, 235)
GREEN        = RGBColor( 40, 175,  90)
RED          = RGBColor(225,  55,  55)
TEAL         = RGBColor( 15, 165, 160)
TEXT_DARK    = RGBColor( 30,  20,  50)
TEXT_MUTED   = RGBColor(110, 100, 130)
TEXT_WHITE   = RGBColor(255, 255, 255)

FONT_NAME = "Segoe UI"


def set_slide_bg(slide, color):
    bg = slide.background
    fill = bg.fill
    fill.solid()
    fill.fore_color.rgb = color


def add_rounded_card(slide, left, top, width, height, fill_color, border_color=None, border_pt=2):
    shape = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left, top, width, height)
    shape.adjustments[0] = 0.06
    shape.fill.solid()
    shape.fill.fore_color.rgb = fill_color
    if border_color:
        shape.line.color.rgb = border_color
        shape.line.width = Pt(border_pt)
    else:
        shape.line.fill.background()
    return shape


def add_header(slide, title_text, subtitle_text, accent_color=PURPLE, slide_num=None):
    # Top accent bar
    bar = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), Inches(13.333), Inches(0.14))
    bar.fill.solid()
    bar.fill.fore_color.rgb = accent_color
    bar.line.fill.background()

    # Title
    tb = slide.shapes.add_textbox(Inches(0.65), Inches(0.35), Inches(11.2), Inches(0.65))
    tf = tb.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = title_text
    p.font.name = FONT_NAME
    p.font.size = Pt(30)
    p.font.bold = True
    p.font.color.rgb = TEXT_DARK

    # Subtitle
    stb = slide.shapes.add_textbox(Inches(0.65), Inches(0.95), Inches(11.2), Inches(0.4))
    stf = stb.text_frame
    stf.word_wrap = True
    sp = stf.paragraphs[0]
    sp.text = subtitle_text
    sp.font.name = FONT_NAME
    sp.font.size = Pt(15)
    sp.font.color.rgb = TEXT_MUTED

    # Slide number pill
    if slide_num is not None:
        pill = add_rounded_card(slide, Inches(12.2), Inches(0.42), Inches(0.6), Inches(0.38), accent_color)
        ptf = pill.text_frame
        ptf.vertical_anchor = MSO_ANCHOR.MIDDLE
        pp = ptf.paragraphs[0]
        pp.text = str(slide_num)
        pp.alignment = PP_ALIGN.CENTER
        pp.font.name = FONT_NAME
        pp.font.size = Pt(13)
        pp.font.bold = True
        pp.font.color.rgb = TEXT_WHITE


def add_bullets(tf, items, font_size=15, color=TEXT_DARK, space_after=8):
    for i, item in enumerate(items):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.space_after = Pt(space_after)
        p.font.name = FONT_NAME
        p.font.size = Pt(font_size)
        p.font.color.rgb = color
        if isinstance(item, tuple):
            lead, rest = item
            r1 = p.add_run()
            r1.text = lead + " "
            r1.font.bold = True
            r1.font.name = FONT_NAME
            r1.font.size = Pt(font_size)
            r1.font.color.rgb = color
            r2 = p.add_run()
            r2.text = rest
            r2.font.name = FONT_NAME
            r2.font.size = Pt(font_size)
            r2.font.color.rgb = color
        else:
            p.text = item


def build_presentation(output_path):
    prs = Presentation()
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)
    blank = prs.slide_layouts[6]

    # ── SLIDE 1: Title Slide ────────────────────────────────────────────────
    s1 = prs.slides.add_slide(blank)
    set_slide_bg(s1, BG_DARK)

    # Decorative corner bubbles
    add_rounded_card(s1, Inches(-0.6), Inches(-0.6), Inches(3.0), Inches(3.0), PURPLE)
    add_rounded_card(s1, Inches(11.0), Inches(5.2), Inches(3.0), Inches(3.0), ORANGE)

    # Badge
    badge = add_rounded_card(s1, Inches(4.5), Inches(1.45), Inches(4.33), Inches(0.5), YELLOW)
    btf = badge.text_frame
    btf.vertical_anchor = MSO_ANCHOR.MIDDLE
    bp = btf.paragraphs[0]
    bp.text = "JAVA SWING DSA ARCADE GAME"
    bp.alignment = PP_ALIGN.CENTER
    bp.font.name = FONT_NAME
    bp.font.size = Pt(14)
    bp.font.bold = True
    bp.font.color.rgb = TEXT_DARK

    # Main Title
    tb = s1.shapes.add_textbox(Inches(1.0), Inches(2.2), Inches(11.333), Inches(1.4))
    tf = tb.text_frame
    p = tf.paragraphs[0]
    p.text = "ZERO HUNTER"
    p.alignment = PP_ALIGN.CENTER
    p.font.name = FONT_NAME
    p.font.size = Pt(64)
    p.font.bold = True
    p.font.color.rgb = YELLOW

    # Subtitle
    tb2 = s1.shapes.add_textbox(Inches(1.5), Inches(3.55), Inches(10.333), Inches(1.0))
    tf2 = tb2.text_frame
    tf2.word_wrap = True
    p2 = tf2.paragraphs[0]
    p2.text = "Find the Longest Zero-Sum Subarray Before Time Runs Out!"
    p2.alignment = PP_ALIGN.CENTER
    p2.font.name = FONT_NAME
    p2.font.size = Pt(24)
    p2.font.color.rgb = TEXT_WHITE

    # Feature pills
    pills = [
        ("O(n) Prefix Sum + HashMap", BLUE),
        ("10+ Levels & Power-Ups", GREEN),
        ("60 FPS Cartoon UI", ORANGE),
        ("Real-Time PCM Audio", PURPLE),
    ]
    px = 1.45
    for label, col in pills:
        c = add_rounded_card(s1, Inches(px), Inches(5.05), Inches(2.45), Inches(0.55), col)
        ctf = c.text_frame
        ctf.vertical_anchor = MSO_ANCHOR.MIDDLE
        cp = ctf.paragraphs[0]
        cp.text = label
        cp.alignment = PP_ALIGN.CENTER
        cp.font.name = FONT_NAME
        cp.font.size = Pt(13)
        cp.font.bold = True
        cp.font.color.rgb = TEXT_WHITE
        px += 2.65

    # ── SLIDE 2: Project Overview ───────────────────────────────────────────
    s2 = prs.slides.add_slide(blank)
    set_slide_bg(s2, BG_CREAM)
    add_header(s2, "Project Overview", "Turning a classic DSA interview problem into a fast-paced arcade game", PURPLE, 2)

    cards_s2 = [
        ("Core Problem", BLUE, [
            ("Goal:", "Find the longest contiguous subarray whose elements sum to 0."),
            ("Constraint:", "Must run in O(n) time and O(n) space."),
            ("Edge Cases:", "All-zero arrays, no zero-sum subarray, negative & duplicate values."),
        ]),
        ("Arcade Gameplay", ORANGE, [
            ("Interactive Selection:", "Click & drag across array blocks with live sum feedback."),
            ("Timed Pressure:", "12s to 30s per level, with 3 lives and combo multipliers."),
            ("Power-Ups:", "Freeze Time, Reveal One, Extra Life, and 2× Score."),
        ]),
        ("Pure Java Stack", GREEN, [
            ("Zero Dependencies:", "100% standard Java Swing & Java Sound API."),
            ("Cartoon Visuals:", "Custom Graphics2D rendering, 60fps loop, confetti particles."),
            ("Deployable:", "Packaged as a standalone executable ZeroHunter.jar."),
        ]),
    ]
    cx = 0.65
    for title, col, bullets in cards_s2:
        card = add_rounded_card(s2, Inches(cx), Inches(1.65), Inches(3.85), Inches(5.15), CARD_WHITE, col, 2.5)
        hdr = add_rounded_card(s2, Inches(cx), Inches(1.65), Inches(3.85), Inches(0.65), col)
        htf = hdr.text_frame
        htf.vertical_anchor = MSO_ANCHOR.MIDDLE
        hp = htf.paragraphs[0]
        hp.text = title
        hp.alignment = PP_ALIGN.CENTER
        hp.font.name = FONT_NAME
        hp.font.size = Pt(18)
        hp.font.bold = True
        hp.font.color.rgb = TEXT_WHITE

        btb = s2.shapes.add_textbox(Inches(cx + 0.25), Inches(2.5), Inches(3.35), Inches(4.0))
        btf = btb.text_frame
        btf.word_wrap = True
        add_bullets(btf, bullets, font_size=15, space_after=14)
        cx += 4.1

    # ── SLIDE 3: Core Algorithm ─────────────────────────────────────────────
    s3 = prs.slides.add_slide(blank)
    set_slide_bg(s3, BG_CREAM)
    add_header(s3, "Core Algorithm: Prefix Sum + HashMap", "Why O(n) beats the O(n²) brute-force approach", BLUE, 3)

    # Left: Algorithm steps
    add_rounded_card(s3, Inches(0.65), Inches(1.65), Inches(7.2), Inches(5.15), CARD_WHITE, BLUE, 2)
    tb3 = s3.shapes.add_textbox(Inches(0.95), Inches(1.85), Inches(6.6), Inches(4.8))
    tf3 = tb3.text_frame
    tf3.word_wrap = True
    add_bullets(tf3, [
        ("1. Initialize:", "sum = 0, maxLen = 0, HashMap<Sum, FirstIndex> = {}"),
        ("2. Traverse:", "For each index i from 0 to n - 1, add arr[i] to sum."),
        ("3. Zero Prefix:", "If sum == 0, subarray [0..i] sums to 0 (length = i + 1)."),
        ("4. Repeated Sum:", "If sum is already in HashMap at index j, then [j+1..i] sums to 0 (length = i - j)."),
        ("5. Key Invariant:", "ONLY store the first occurrence of each prefix sum so future matches span the maximum length!"),
    ], font_size=16, space_after=14)

    # Right: Complexity & Math card
    add_rounded_card(s3, Inches(8.15), Inches(1.65), Inches(4.5), Inches(2.4), BG_DARK, YELLOW, 2.5)
    mtb = s3.shapes.add_textbox(Inches(8.4), Inches(1.85), Inches(4.0), Inches(2.0))
    mtf = mtb.text_frame
    mtf.word_wrap = True
    mp = mtf.paragraphs[0]
    mp.text = "Key Mathematical Insight"
    mp.font.name = FONT_NAME
    mp.font.size = Pt(17)
    mp.font.bold = True
    mp.font.color.rgb = YELLOW
    mp2 = mtf.add_paragraph()
    mp2.space_before = Pt(10)
    mp2.text = "If PrefixSum[i] == PrefixSum[j] (with j < i), then:\n\narr[j+1] + ... + arr[i] = 0"
    mp2.font.name = FONT_NAME
    mp2.font.size = Pt(15)
    mp2.font.color.rgb = TEXT_WHITE

    # Complexity Table
    table_shape = s3.shapes.add_table(3, 3, Inches(8.15), Inches(4.35), Inches(4.5), Inches(2.45))
    tbl = table_shape.table
    headers = ["Approach", "Time", "Space"]
    rows = [
        ["Brute Force", "O(n²)", "O(1)"],
        ["Prefix Sum + HashMap", "O(n)", "O(n)"],
    ]
    for c_idx, h in enumerate(headers):
        cell = tbl.cell(0, c_idx)
        cell.fill.solid()
        cell.fill.fore_color.rgb = BLUE
        p = cell.text_frame.paragraphs[0]
        p.text = h
        p.font.name = FONT_NAME
        p.font.size = Pt(14)
        p.font.bold = True
        p.font.color.rgb = TEXT_WHITE
    for r_idx, row in enumerate(rows, start=1):
        for c_idx, val in enumerate(row):
            cell = tbl.cell(r_idx, c_idx)
            cell.fill.solid()
            cell.fill.fore_color.rgb = CARD_WHITE if r_idx == 1 else RGBColor(230, 250, 235)
            p = cell.text_frame.paragraphs[0]
            p.text = val
            p.font.name = FONT_NAME
            p.font.size = Pt(14)
            p.font.bold = (r_idx == 2)
            p.font.color.rgb = TEXT_DARK

    # ── SLIDE 4: Worked Example ─────────────────────────────────────────────
    s4 = prs.slides.add_slide(blank)
    set_slide_bg(s4, BG_CREAM)
    add_header(s4, "Worked Example: Level 4", "Tracing [15, -2, 2, -8, 1, 7, 10, 23] step by step", GREEN, 4)

    arr = [15, -2, 2, -8, 1, 7, 10, 23]
    bx = 0.85
    for idx, val in enumerate(arr):
        in_ans = 1 <= idx <= 5
        col = GREEN if in_ans else CARD_WHITE
        bdr = RGBColor(20, 130, 60) if in_ans else TEXT_MUTED
        blk = add_rounded_card(s4, Inches(bx), Inches(1.65), Inches(1.3), Inches(1.05), col, bdr, 2.5)
        btf = blk.text_frame
        btf.vertical_anchor = MSO_ANCHOR.MIDDLE
        bp = btf.paragraphs[0]
        bp.text = f"{val}\n[{idx}]"
        bp.alignment = PP_ALIGN.CENTER
        bp.font.name = FONT_NAME
        bp.font.size = Pt(18)
        bp.font.bold = True
        bp.font.color.rgb = TEXT_WHITE if in_ans else TEXT_DARK
        bx += 1.48

    # Trace table
    t4_shape = s4.shapes.add_table(9, 5, Inches(0.85), Inches(2.95), Inches(11.65), Inches(3.9))
    t4 = t4_shape.table
    t4_headers = ["Index (i)", "arr[i]", "Running Sum", "HashMap Lookup / Action", "Max Length"]
    trace_rows = [
        ["0", "15", "15", "New → Store (15 → 0)", "0"],
        ["1", "-2", "13", "New → Store (13 → 1)", "0"],
        ["2", "2",  "15", "Found 15 at idx 0! Span [1..2] = 2", "2"],
        ["3", "-8", "7",  "New → Store (7 → 3)", "2"],
        ["4", "1",  "8",  "New → Store (8 → 4)", "2"],
        ["5", "7",  "15", "Found 15 at idx 0! Span [1..5] = 5 ★", "5"],
        ["6", "10", "25", "New → Store (25 → 6)", "5"],
        ["7", "23", "48", "New → Store (48 → 7)", "5"],
    ]
    for c_idx, h in enumerate(t4_headers):
        cell = t4.cell(0, c_idx)
        cell.fill.solid()
        cell.fill.fore_color.rgb = PURPLE
        p = cell.text_frame.paragraphs[0]
        p.text = h
        p.font.name = FONT_NAME
        p.font.size = Pt(13)
        p.font.bold = True
        p.font.color.rgb = TEXT_WHITE
    for r_idx, row in enumerate(trace_rows, start=1):
        is_best = (r_idx == 6)
        for c_idx, val in enumerate(row):
            cell = t4.cell(r_idx, c_idx)
            cell.fill.solid()
            cell.fill.fore_color.rgb = RGBColor(220, 250, 228) if is_best else CARD_WHITE
            p = cell.text_frame.paragraphs[0]
            p.text = val
            p.font.name = FONT_NAME
            p.font.size = Pt(12)
            p.font.bold = is_best
            p.font.color.rgb = TEXT_DARK

    # ── SLIDE 5: Game Mechanics & Levels ────────────────────────────────────
    s5 = prs.slides.add_slide(blank)
    set_slide_bg(s5, BG_CREAM)
    add_header(s5, "Game Mechanics & Progression", "10 handcrafted levels + endless random INSANE mode", ORANGE, 5)

    add_rounded_card(s5, Inches(0.65), Inches(1.65), Inches(5.9), Inches(5.15), CARD_WHITE, ORANGE, 2)
    tb5 = s5.shapes.add_textbox(Inches(0.95), Inches(1.85), Inches(5.3), Inches(4.8))
    tf5 = tb5.text_frame
    tf5.word_wrap = True
    add_bullets(tf5, [
        ("Click & Drag Selection:", "Drag across blocks to highlight a contiguous subarray; live sum badge updates instantly."),
        ("Quick Submit:", "Press ENTER or double-click a single block to submit."),
        ("No Zero Sum Button:", "Dedicated action when no subarray sums to 0 (e.g. [1, 2, 3, 4])."),
        ("3 Lives & Timer:", "Wrong answers or timeouts cost 1 heart ❤. 0 lives triggers Game Over."),
        ("Endless Mode:", "Beyond Level 10, GameEngine generates random INSANE arrays solved via HashMap."),
    ], font_size=15, space_after=14)

    # Right: Difficulty table
    t5_shape = s5.shapes.add_table(5, 4, Inches(6.85), Inches(1.65), Inches(5.8), Inches(5.15))
    t5 = t5_shape.table
    d_headers = ["Difficulty", "Levels", "Time Limit", "Base Points"]
    d_rows = [
        ["EASY",   "1 – 3",   "25 – 30s", "100 – 150"],
        ["MEDIUM", "4 – 6",   "20 – 22s", "200 – 250"],
        ["HARD",   "7 – 9",   "15 – 18s", "300 – 400"],
        ["INSANE", "10+",     "12s",      "500 – 600"],
    ]
    for c_idx, h in enumerate(d_headers):
        cell = t5.cell(0, c_idx)
        cell.fill.solid()
        cell.fill.fore_color.rgb = ORANGE
        p = cell.text_frame.paragraphs[0]
        p.text = h
        p.font.name = FONT_NAME
        p.font.size = Pt(14)
        p.font.bold = True
        p.font.color.rgb = TEXT_WHITE
    diff_colors = [RGBColor(230,250,235), RGBColor(230,242,255), RGBColor(255,243,220), RGBColor(255,225,225)]
    for r_idx, row in enumerate(d_rows, start=1):
        for c_idx, val in enumerate(row):
            cell = t5.cell(r_idx, c_idx)
            cell.fill.solid()
            cell.fill.fore_color.rgb = diff_colors[r_idx - 1]
            p = cell.text_frame.paragraphs[0]
            p.text = val
            p.font.name = FONT_NAME
            p.font.size = Pt(14)
            p.font.bold = (c_idx == 0)
            p.font.color.rgb = TEXT_DARK

    # ── SLIDE 6: Power-Ups & Scoring ────────────────────────────────────────
    s6 = prs.slides.add_slide(blank)
    set_slide_bg(s6, BG_CREAM)
    add_header(s6, "Power-Ups & Scoring Formula", "Strategic boosts and combo multipliers", PURPLE, 6)

    pups = [
        ("❄ Freeze Time", "Stops the countdown timer for 5 seconds so you can calculate safely.", BLUE),
        ("💡 Reveal One",  "Highlights the starting index of the longest zero-sum subarray.", PURPLE),
        ("❤ Extra Life",   "Restores one heart (up to 5 max) to keep your run alive.", RED),
        ("✦ 2× Score",     "Doubles all points earned on your next correct submission.", ORANGE),
    ]
    px = 0.65
    for title, desc, col in pups:
        add_rounded_card(s6, Inches(px), Inches(1.65), Inches(2.85), Inches(2.7), CARD_WHITE, col, 2.5)
        hdr = add_rounded_card(s6, Inches(px), Inches(1.65), Inches(2.85), Inches(0.6), col)
        htf = hdr.text_frame
        htf.vertical_anchor = MSO_ANCHOR.MIDDLE
        hp = htf.paragraphs[0]
        hp.text = title
        hp.alignment = PP_ALIGN.CENTER
        hp.font.name = FONT_NAME
        hp.font.size = Pt(15)
        hp.font.bold = True
        hp.font.color.rgb = TEXT_WHITE

        dtb = s6.shapes.add_textbox(Inches(px + 0.18), Inches(2.4), Inches(2.5), Inches(1.8))
        dtf = dtb.text_frame
        dtf.word_wrap = True
        dp = dtf.paragraphs[0]
        dp.text = desc
        dp.font.name = FONT_NAME
        dp.font.size = Pt(14)
        dp.font.color.rgb = TEXT_DARK
        px += 3.08

    # Scoring Formula Banner
    add_rounded_card(s6, Inches(0.65), Inches(4.65), Inches(12.0), Inches(2.15), BG_DARK, YELLOW, 2.5)
    stb6 = s6.shapes.add_textbox(Inches(0.95), Inches(4.85), Inches(11.4), Inches(1.8))
    stf6 = stb6.text_frame
    stf6.word_wrap = True
    add_bullets(stf6, [
        ("Scoring Formula:", "Points = (BasePoints + LongestBonus) × ComboMultiplier × (2 if 2× Active) + TimeBonus"),
        ("Longest Bonus:", "+50% extra points when you find the exact longest zero-sum subarray."),
        ("Combo & Time:", "Consecutive wins stack up to 5× combo; each remaining second adds +10 pts."),
    ], font_size=15, color=TEXT_WHITE, space_after=10)

    # ── SLIDE 7: Cartoon UI & Particle System ───────────────────────────────
    s7 = prs.slides.add_slide(blank)
    set_slide_bg(s7, BG_CREAM)
    add_header(s7, "Cartoon UI, Animations & Particles", "Custom 60 FPS Java2D rendering in Theme.java & ParticleSystem.java", TEAL, 7)

    cards_s7 = [
        ("Menu & Overlays", PURPLE, [
            ("MenuPanel:", "Animated HSB gradient sky, 18 floating stars, and bouncing ZERO HUNTER title."),
            ("HowToPlayDialog:", "Styled modal guide explaining controls, power-ups, and scoring."),
            ("GameOverPanel:", "Win/Loss summary card with Final Score, Levels Cleared, Max Combo, and Event Log."),
        ]),
        ("60 FPS Feedback", GREEN, [
            ("ParticleSystem:", "Gravity-driven confetti bursts (60 particles) on correct answers."),
            ("Floating Text:", "Rising '+pts' and 'COMBO!' labels with smooth alpha fade-out."),
            ("Screen Shake:", "Damped sinusoidal camera shake + red burst on wrong submissions."),
        ]),
    ]
    cx = 0.65
    for title, col, bullets in cards_s7:
        add_rounded_card(s7, Inches(cx), Inches(1.65), Inches(5.85), Inches(5.15), CARD_WHITE, col, 2.5)
        hdr = add_rounded_card(s7, Inches(cx), Inches(1.65), Inches(5.85), Inches(0.65), col)
        htf = hdr.text_frame
        htf.vertical_anchor = MSO_ANCHOR.MIDDLE
        hp = htf.paragraphs[0]
        hp.text = title
        hp.alignment = PP_ALIGN.CENTER
        hp.font.name = FONT_NAME
        hp.font.size = Pt(18)
        hp.font.bold = True
        hp.font.color.rgb = TEXT_WHITE

        btb = s7.shapes.add_textbox(Inches(cx + 0.3), Inches(2.5), Inches(5.25), Inches(4.0))
        btf = btb.text_frame
        btf.word_wrap = True
        add_bullets(btf, bullets, font_size=15, space_after=16)
        cx += 6.15

    # ── SLIDE 8: Synthesized Sound Engine ───────────────────────────────────
    s8 = prs.slides.add_slide(blank)
    set_slide_bg(s8, BG_CREAM)
    add_header(s8, "Real-Time Synthesized Sound Engine", "Zero external audio files — pure PCM math in SoundEngine.java", RED, 8)

    add_rounded_card(s8, Inches(0.65), Inches(1.65), Inches(5.4), Inches(5.15), BG_DARK, YELLOW, 2.5)
    tb8 = s8.shapes.add_textbox(Inches(0.95), Inches(1.9), Inches(4.8), Inches(4.6))
    tf8 = tb8.text_frame
    tf8.word_wrap = True
    add_bullets(tf8, [
        ("44.1 kHz / 16-bit PCM:", "Generated via javax.sound.sampled.SourceDataLine."),
        ("4 Waveforms:", "Sine, Square, Triangle, and Sawtooth generators."),
        ("ADSR Envelope:", "Smooth Attack, Decay, Sustain, and Release shaping."),
        ("Non-Blocking:", "Single-thread daemon ExecutorService keeps UI at 60 FPS."),
    ], font_size=15, color=TEXT_WHITE, space_after=16)

    # Sound catalog table
    t8_shape = s8.shapes.add_table(7, 2, Inches(6.35), Inches(1.65), Inches(6.3), Inches(5.15))
    t8 = t8_shape.table
    t8_headers = ["Game Event", "Synthesized Audio Effect"]
    t8_rows = [
        ["Correct / Perfect", "Ascending C-major arpeggio / 4-note fanfare chord"],
        ["Wrong Answer",      "Descending square-wave pitch bend (400Hz → 100Hz)"],
        ["Timer Tick",        "Soft 880Hz sine tick; urgent 1200Hz double-beep ≤ 5s"],
        ["Combo Streak",      "Pitch-escalating 3-note triad scaled by combo count"],
        ["Power-Up / Freeze", "6-note sparkle arpeggio / descending sweep"],
        ["Block Drag",        "Soft 600Hz pop + 1-pole filtered white-noise whoosh"],
    ]
    for c_idx, h in enumerate(t8_headers):
        cell = t8.cell(0, c_idx)
        cell.fill.solid()
        cell.fill.fore_color.rgb = RED
        p = cell.text_frame.paragraphs[0]
        p.text = h
        p.font.name = FONT_NAME
        p.font.size = Pt(14)
        p.font.bold = True
        p.font.color.rgb = TEXT_WHITE
    for r_idx, row in enumerate(t8_rows, start=1):
        for c_idx, val in enumerate(row):
            cell = t8.cell(r_idx, c_idx)
            cell.fill.solid()
            cell.fill.fore_color.rgb = CARD_WHITE if r_idx % 2 == 1 else RGBColor(255, 244, 244)
            p = cell.text_frame.paragraphs[0]
            p.text = val
            p.font.name = FONT_NAME
            p.font.size = Pt(13)
            p.font.bold = (c_idx == 0)
            p.font.color.rgb = TEXT_DARK

    # ── SLIDE 9: Code Architecture ──────────────────────────────────────────
    s9 = prs.slides.add_slide(blank)
    set_slide_bg(s9, BG_CREAM)
    add_header(s9, "Software Architecture", "Clean separation across 4 Java packages", BLUE, 9)

    pkgs = [
        ("src/Main.java", "Entry point; configures LCD antialiasing and launches ZeroHunterGame.", PURPLE),
        ("game/ZeroHunterGame.java", "Top-level JFrame with CardLayout routing Menu, Game, Banner, and GameOver.", BLUE),
        ("engine/GameEngine.java", "Level pool, random level generator, O(n) HashMap solver, scoring & power-ups.", GREEN),
        ("ui/ (4 classes)", "MenuPanel, GamePanel (HUD + input), GameOverPanel, and HowToPlayDialog.", ORANGE),
        ("util/ (3 classes)", "Theme (colors/fonts), ParticleSystem (confetti/text), SoundEngine (PCM audio).", RED),
    ]
    py = 1.65
    for name, desc, col in pkgs:
        add_rounded_card(s9, Inches(0.65), Inches(py), Inches(12.0), Inches(0.92), CARD_WHITE, col, 2)
        tag = add_rounded_card(s9, Inches(0.8), Inches(py + 0.16), Inches(3.2), Inches(0.6), col)
        ttf = tag.text_frame
        ttf.vertical_anchor = MSO_ANCHOR.MIDDLE
        tp = ttf.paragraphs[0]
        tp.text = name
        tp.alignment = PP_ALIGN.CENTER
        tp.font.name = FONT_NAME
        tp.font.size = Pt(13)
        tp.font.bold = True
        tp.font.color.rgb = TEXT_WHITE

        dtb = s9.shapes.add_textbox(Inches(4.2), Inches(py + 0.22), Inches(8.2), Inches(0.5))
        dtf = dtb.text_frame
        dtf.word_wrap = True
        dp = dtf.paragraphs[0]
        dp.text = desc
        dp.font.name = FONT_NAME
        dp.font.size = Pt(15)
        dp.font.color.rgb = TEXT_DARK
        py += 1.06

    # ── SLIDE 10: Build & Run ───────────────────────────────────────────────
    s10 = prs.slides.add_slide(blank)
    set_slide_bg(s10, BG_DARK)
    add_header(s10, "Build, Package & Play", "Run ZeroHunter.jar anywhere with Java 11+", YELLOW, 10)
    # Fix header text color for dark slide
    s10.shapes[1].text_frame.paragraphs[0].font.color.rgb = TEXT_WHITE
    s10.shapes[2].text_frame.paragraphs[0].font.color.rgb = YELLOW

    add_rounded_card(s10, Inches(0.65), Inches(1.75), Inches(12.0), Inches(2.2), RGBColor(45, 32, 85), BLUE, 2)
    c10 = s10.shapes.add_textbox(Inches(0.95), Inches(1.95), Inches(11.4), Inches(1.8))
    ctf10 = c10.text_frame
    ctf10.word_wrap = True
    p_cmd_hdr = ctf10.paragraphs[0]
    p_cmd_hdr.text = "Compile & Package Commands"
    p_cmd_hdr.font.name = FONT_NAME
    p_cmd_hdr.font.size = Pt(16)
    p_cmd_hdr.font.bold = True
    p_cmd_hdr.font.color.rgb = YELLOW
    p_cmd = ctf10.add_paragraph()
    p_cmd.space_before = Pt(8)
    p_cmd.text = "javac -d bin src/util/*.java src/engine/*.java src/ui/*.java src/game/*.java src/Main.java\njar cfm ZeroHunter.jar MANIFEST.MF -C bin .\njava -jar ZeroHunter.jar"
    p_cmd.font.name = "Consolas"
    p_cmd.font.size = Pt(15)
    p_cmd.font.color.rgb = TEXT_WHITE

    add_rounded_card(s10, Inches(0.65), Inches(4.3), Inches(12.0), Inches(2.3), RGBColor(45, 32, 85), GREEN, 2)
    c10b = s10.shapes.add_textbox(Inches(0.95), Inches(4.5), Inches(11.4), Inches(1.9))
    ctf10b = c10b.text_frame
    ctf10b.word_wrap = True
    add_bullets(ctf10b, [
        ("Key Takeaway:", "HashMap + Prefix Sum turns an O(n²) search into an O(n) real-time arcade mechanic."),
        ("Zero External Dependencies:", "Pure Java Swing, Java2D, and javax.sound.sampled."),
        ("Thank You!", "Ready to hunt some zero-sum subarrays — press PLAY NOW!"),
    ], font_size=16, color=TEXT_WHITE, space_after=12)

    prs.save(output_path)
    print(f"Presentation saved to: {output_path}")


if __name__ == "__main__":
    build_presentation(
        "/Users/oletiyaswanth/.gemini/antigravity/scratch/LongestZeroSumVisualizer/ZeroHunter_Presentation.pptx"
    )
