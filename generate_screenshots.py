import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

W, H = 1080, 1920
font_bold = "/usr/share/fonts/truetype/liberation2/LiberationSans-Bold.ttf"
font_reg = "/usr/share/fonts/truetype/liberation2/LiberationSans-Regular.ttf"

def get_font(size, bold=False):
    path = font_bold if bold else font_reg
    return ImageFont.truetype(path, size)

def create_gradient(w, h, c1, c2):
    base = Image.new("RGB", (w, h), c1)
    top = Image.new("RGB", (w, h), c2)
    mask = Image.new("L", (w, h))
    mask_data = []
    for y in range(h):
        val = int(255 * (y / h))
        mask_data.extend([val] * w)
    mask.putdata(mask_data)
    base.paste(top, (0, 0), mask)
    return base

def draw_phone_frame(canvas, phone_x, phone_y, phone_w, phone_h, screen_img):
    # Shadow
    shadow = Image.new("RGBA", (phone_w + 60, phone_h + 60), (0, 0, 0, 0))
    s_draw = ImageDraw.Draw(shadow)
    s_draw.rounded_rectangle([30, 30, phone_w + 30, phone_h + 30], radius=54, fill=(0, 0, 0, 90))
    shadow = shadow.filter(ImageFilter.GaussianBlur(24))
    canvas.paste(shadow, (phone_x - 30, phone_y - 20), shadow)

    # Bezel
    draw = ImageDraw.Draw(canvas)
    draw.rounded_rectangle([phone_x, phone_y, phone_x + phone_w, phone_y + phone_h], radius=50, fill=(24, 28, 36), outline=(60, 66, 80), width=6)
    
    # Screen inner area
    border = 12
    sx = phone_x + border
    sy = phone_y + border
    sw = phone_w - (border * 2)
    sh = phone_h - (border * 2)

    # Paste screen content rounded
    screen_resized = screen_img.resize((sw, sh), Image.LANCZOS)
    screen_mask = Image.new("L", (sw, sh), 0)
    m_draw = ImageDraw.Draw(screen_mask)
    m_draw.rounded_rectangle([0, 0, sw, sh], radius=40, fill=255)
    canvas.paste(screen_resized, (sx, sy), screen_mask)

    # Draw camera punchhole pill
    cam_w, cam_h = 100, 24
    cam_x = phone_x + (phone_w - cam_w) // 2
    cam_y = phone_y + border + 14
    draw.rounded_rectangle([cam_x, cam_y, cam_x + cam_w, cam_y + cam_h], radius=12, fill=(10, 12, 16))

def draw_status_bar(draw, w, dark=True):
    fg = (30, 41, 59) if dark else (248, 250, 252)
    font_sm = get_font(20, bold=True)
    draw.text((36, 16), "9:41", font=font_sm, fill=fg)
    # Wifi & battery indicators
    draw.rounded_rectangle([w - 65, 18, w - 35, 34], radius=3, outline=fg, width=2)
    draw.rectangle([w - 62, 21, w - 42, 31], fill=fg)
    draw.rectangle([w - 33, 23, w - 31, 29], fill=fg)

def draw_bottom_nav(draw, w, h, active_idx=0):
    nav_h = 90
    y0 = h - nav_h
    draw.rectangle([0, y0, w, h], fill=(255, 255, 255), outline=(226, 232, 240), width=1)
    tabs = ["Explore", "Favorites", "Add Recipe", "Grocery"]
    tab_w = w // 4
    for i, title in enumerate(tabs):
        tx = i * tab_w + tab_w // 2
        is_act = (i == active_idx)
        color = (230, 74, 25) if is_act else (148, 163, 184)
        dot_y = y0 + 32
        draw.ellipse([tx - 12, dot_y - 12, tx + 12, dot_y + 12], fill=color if is_act else (203, 213, 225))
        draw.text((tx, y0 + 60), title, font=get_font(16, bold=is_act), fill=color, anchor="mm")

# --- SCREEN 1: EXPLORE / HOME ---
def generate_screen1():
    sw, sh = 750, 1330
    img = Image.new("RGB", (sw, sh), (248, 249, 252))
    draw = ImageDraw.Draw(img)
    draw_status_bar(draw, sw, dark=True)

    # Top app bar
    draw.text((36, 68), "Recipe Studio", font=get_font(34, bold=True), fill=(230, 74, 25))
    draw.text((36, 110), "What would you like to cook today?", font=get_font(19), fill=(100, 116, 139))

    # Search bar
    draw.rounded_rectangle([36, 150, sw - 36, 206], radius=16, fill=(255, 255, 255), outline=(226, 232, 240), width=2)
    draw.text((60, 178), "🔍  Search 1,000+ dishes, pasta, salads...", font=get_font(18), fill=(148, 163, 184), anchor="lm")

    # Categories
    cats = [("All", True), ("Italian", False), ("Indian", False), ("Healthy", False), ("Desserts", False)]
    cx = 36
    for name, act in cats:
        cw = 110 if len(name) > 4 else 80
        bg = (230, 74, 25) if act else (255, 255, 255)
        tc = (255, 255, 255) if act else (71, 85, 105)
        draw.rounded_rectangle([cx, 224, cx + cw, 268], radius=22, fill=bg, outline=(226, 232, 240) if not act else None, width=1)
        draw.text((cx + cw // 2, 246), name, font=get_font(18, bold=act), fill=tc, anchor="mm")
        cx += cw + 14

    # Featured Recipe Card 1
    draw.rounded_rectangle([36, 294, sw - 36, 650], radius=24, fill=(255, 255, 255), outline=(226, 232, 240), width=1)
    # Image placeholder with warm color
    draw.rounded_rectangle([48, 306, sw - 48, 510], radius=18, fill=(255, 112, 67))
    draw.text((sw // 2, 408), "🍕 Classic Margherita Pizza", font=get_font(26, bold=True), fill=(255, 255, 255), anchor="mm")
    draw.text((sw // 2, 444), "Woodfired crust with fresh basil & mozzarella", font=get_font(17), fill=(255, 243, 224), anchor="mm")
    
    # Card details
    draw.text((54, 532), "Classic Margherita Pizza", font=get_font(24, bold=True), fill=(30, 41, 59))
    draw.text((54, 568), "★ 4.9 (248 reviews) • ⏱️ 25 mins • 👤 4 Servings", font=get_font(18), fill=(71, 85, 105))
    draw.rounded_rectangle([54, 600, 160, 634], radius=8, fill=(255, 243, 224))
    draw.text((107, 617), "Vegetarian", font=get_font(15, bold=True), fill=(230, 74, 25), anchor="mm")

    # Featured Recipe Card 2
    draw.rounded_rectangle([36, 674, sw - 36, 1030], radius=24, fill=(255, 255, 255), outline=(226, 232, 240), width=1)
    draw.rounded_rectangle([48, 686, sw - 48, 890], radius=18, fill=(255, 167, 38))
    draw.text((sw // 2, 788), "🥘 Royal Paneer Butter Masala", font=get_font(26, bold=True), fill=(255, 255, 255), anchor="mm")
    draw.text((sw // 2, 824), "Velvety spiced tomato cashew gravy", font=get_font(17), fill=(255, 248, 225), anchor="mm")
    
    draw.text((54, 912), "Paneer Butter Masala", font=get_font(24, bold=True), fill=(30, 41, 59))
    draw.text((54, 948), "★ 5.0 (412 reviews) • ⏱️ 35 mins • 👤 4 Servings", font=get_font(18), fill=(71, 85, 105))
    draw.rounded_rectangle([54, 980, 150, 1014], radius=8, fill=(237, 247, 237))
    draw.text((102, 997), "Top Rated", font=get_font(15, bold=True), fill=(46, 125, 50), anchor="mm")

    draw_bottom_nav(draw, sw, sh, active_idx=0)
    return img

# --- SCREEN 2: COOKING TIMER ---
def generate_screen2():
    sw, sh = 750, 1330
    img = Image.new("RGB", (sw, sh), (248, 249, 252))
    draw = ImageDraw.Draw(img)
    draw_status_bar(draw, sw, dark=True)

    # Top bar
    draw.text((36, 68), "← Cooking Mode", font=get_font(28, bold=True), fill=(30, 41, 59))
    draw.text((36, 108), "Step 3 of 5: Simmering Gravy", font=get_font(18), fill=(100, 116, 139))

    # Big Timer Card
    draw.rounded_rectangle([36, 150, sw - 36, 680], radius=28, fill=(255, 255, 255), outline=(226, 232, 240), width=1)
    
    # Circular Timer
    cx, cy, r = sw // 2, 380, 160
    draw.arc([cx - r, cy - r, cx + r, cy + r], start=0, end=360, fill=(241, 245, 249), width=20)
    draw.arc([cx - r, cy - r, cx + r, cy + r], start=-90, end=170, fill=(230, 74, 25), width=20)

    draw.text((cx, cy - 25), "12:45", font=get_font(68, bold=True), fill=(30, 41, 59), anchor="mm")
    draw.text((cx, cy + 35), "MINUTES REMAINING", font=get_font(18, bold=True), fill=(148, 163, 184), anchor="mm")
    draw.text((cx, cy + 70), "🔔 Sound & Vibration Alert Active", font=get_font(16), fill=(46, 125, 50), anchor="mm")

    # Control buttons
    btn_w, btn_h = 280, 64
    bx1 = cx - btn_w - 15
    bx2 = cx + 15
    draw.rounded_rectangle([bx1, 580, bx1 + btn_w, 580 + btn_h], radius=18, fill=(230, 74, 25))
    draw.text((bx1 + btn_w // 2, 580 + btn_h // 2), "⏸  Pause Timer", font=get_font(20, bold=True), fill=(255, 255, 255), anchor="mm")

    draw.rounded_rectangle([bx2, 580, bx2 + btn_w, 580 + btn_h], radius=18, fill=(241, 245, 249))
    draw.text((bx2 + btn_w // 2, 580 + btn_h // 2), "🔄  Reset", font=get_font(20, bold=True), fill=(71, 85, 105), anchor="mm")

    # Current Instruction Card
    draw.rounded_rectangle([36, 716, sw - 36, 960], radius=24, fill=(255, 255, 255), outline=(226, 232, 240), width=1)
    draw.text((60, 748), "Current Instruction:", font=get_font(22, bold=True), fill=(230, 74, 25))
    inst_text = "Cover the pan with a lid and cook on medium-low flame for 15 minutes. Stir occasionally until butter separates from the gravy."
    draw.text((60, 792), inst_text, font=get_font(18), fill=(51, 65, 85))
    draw.rounded_rectangle([60, 890, 220, 930], radius=10, fill=(255, 243, 224))
    draw.text((140, 910), "🔥 Medium Heat", font=get_font(16, bold=True), fill=(230, 74, 25), anchor="mm")

    # Next step teaser
    draw.rounded_rectangle([36, 984, sw - 36, 1100], radius=20, fill=(241, 245, 249))
    draw.text((60, 1018), "Next: Add Kasuri Methi & Cream", font=get_font(20, bold=True), fill=(100, 116, 139))
    draw.text((60, 1052), "Step 4 of 5 • Estimated 3 mins", font=get_font(16), fill=(148, 163, 184))

    draw_bottom_nav(draw, sw, sh, active_idx=0)
    return img

# --- SCREEN 3: INGREDIENT SCALER ---
def generate_screen3():
    sw, sh = 750, 1330
    img = Image.new("RGB", (sw, sh), (248, 249, 252))
    draw = ImageDraw.Draw(img)
    draw_status_bar(draw, sw, dark=True)

    # Top Bar
    draw.text((36, 68), "← Ingredients & Scaling", font=get_font(28, bold=True), fill=(30, 41, 59))
    draw.text((36, 108), "Classic Creamy Butter Chicken", font=get_font(18), fill=(100, 116, 139))

    # Serving Scaler Widget
    draw.rounded_rectangle([36, 150, sw - 36, 290], radius=24, fill=(255, 255, 255), outline=(226, 232, 240), width=1)
    draw.text((60, 184), "Adjust Servings:", font=get_font(20, bold=True), fill=(30, 41, 59))
    draw.text((60, 216), "Ingredients scale automatically", font=get_font(16), fill=(100, 116, 139))

    # Stepper control
    cx = sw - 160
    draw.rounded_rectangle([cx - 100, 180, cx + 100, 248], radius=16, fill=(255, 243, 224))
    draw.text((cx - 70, 214), "−", font=get_font(32, bold=True), fill=(230, 74, 25), anchor="mm")
    draw.text((cx, 214), "4 People", font=get_font(20, bold=True), fill=(230, 74, 25), anchor="mm")
    draw.text((cx + 70, 214), "+", font=get_font(32, bold=True), fill=(230, 74, 25), anchor="mm")

    # Ingredients list
    draw.text((36, 320), "Required Ingredients (4 Servings):", font=get_font(22, bold=True), fill=(30, 41, 59))

    items = [
        ("🍗  Fresh Chicken Breast / Paneer", "600 g (Cubed)"),
        ("🍅  Ripe Tomatoes (Pureed)", "4 Medium cups"),
        ("🧈  Unsalted Dairy Butter", "4 Tablespoons"),
        ("🥛  Fresh Heavy Cooking Cream", "1/2 Cup"),
        ("🧄  Ginger-Garlic Paste", "2 Tablespoons"),
        ("🌿  Dried Kasuri Methi", "1 Tablespoon"),
        ("🌶️  Kashmiri Chili Powder", "1.5 Teaspoons"),
        ("🧂  Himalayan Rock Salt", "To taste")
    ]

    iy = 360
    for name, qty in items:
        draw.rounded_rectangle([36, iy, sw - 36, iy + 72], radius=16, fill=(255, 255, 255), outline=(226, 232, 240), width=1)
        # Checkbox circle
        draw.ellipse([56, iy + 22, 84, iy + 50], outline=(203, 213, 225), width=2)
        draw.text((102, iy + 36), name, font=get_font(19, bold=True), fill=(30, 41, 59), anchor="lm")
        draw.text((sw - 60, iy + 36), qty, font=get_font(18, bold=True), fill=(230, 74, 25), anchor="rm")
        iy += 84

    # Add to Grocery Button
    draw.rounded_rectangle([36, 1070, sw - 36, 1146], radius=20, fill=(230, 74, 25))
    draw.text((sw // 2, 1108), "🛒  Add All Ingredients to Grocery List", font=get_font(22, bold=True), fill=(255, 255, 255), anchor="mm")

    draw_bottom_nav(draw, sw, sh, active_idx=3)
    return img

# --- SCREEN 4: GROCERY & CUSTOM RECIPES ---
def generate_screen4():
    sw, sh = 750, 1330
    img = Image.new("RGB", (sw, sh), (248, 249, 252))
    draw = ImageDraw.Draw(img)
    draw_status_bar(draw, sw, dark=True)

    # Top Bar
    draw.text((36, 68), "Smart Grocery List 🛒", font=get_font(32, bold=True), fill=(30, 41, 59))
    draw.text((36, 108), "Offline Synced • 5 Items Remaining", font=get_font(18), fill=(46, 125, 50))

    # Add item input
    draw.rounded_rectangle([36, 146, sw - 36, 210], radius=16, fill=(255, 255, 255), outline=(226, 232, 240), width=1)
    draw.text((60, 178), "+  Add new grocery item...", font=get_font(18), fill=(148, 163, 184), anchor="lm")
    draw.rounded_rectangle([sw - 140, 154, sw - 48, 202], radius=12, fill=(230, 74, 25))
    draw.text((sw - 94, 178), "Add", font=get_font(18, bold=True), fill=(255, 255, 255), anchor="mm")

    # Grocery items
    groceries = [
        ("Fresh Heavy Cream", "250 ml", False),
        ("Kashmiri Red Chili", "100 g", False),
        ("Fresh Basil Leaves", "1 bunch", False),
        ("Extra Virgin Olive Oil", "500 ml", True),
        ("Parmesan Cheese Block", "200 g", True)
    ]

    gy = 236
    for name, qty, done in groceries:
        bg = (248, 250, 252) if done else (255, 255, 255)
        tc = (148, 163, 184) if done else (30, 41, 59)
        draw.rounded_rectangle([36, gy, sw - 36, gy + 70], radius=16, fill=bg, outline=(226, 232, 240), width=1)
        if done:
            draw.ellipse([56, gy + 21, 84, gy + 49], fill=(46, 125, 50))
            draw.text((70, gy + 35), "✓", font=get_font(18, bold=True), fill=(255, 255, 255), anchor="mm")
        else:
            draw.ellipse([56, gy + 21, 84, gy + 49], outline=(203, 213, 225), width=2)
        draw.text((104, gy + 35), name, font=get_font(19, bold=not done), fill=tc, anchor="lm")
        draw.text((sw - 60, gy + 35), qty, font=get_font(17), fill=tc, anchor="rm")
        gy += 82

    # Privacy Card Banner
    draw.rounded_rectangle([36, 680, sw - 36, 1140], radius=24, fill=(255, 255, 255), outline=(226, 232, 240), width=1)
    draw.text((60, 716), "🔒 Private vs Public Recipe Creation", font=get_font(24, bold=True), fill=(230, 74, 25))
    draw.text((60, 756), "You control who sees your recipes:", font=get_font(18), fill=(100, 116, 139))

    # Toggle mockup 1
    draw.rounded_rectangle([60, 800, sw - 60, 930], radius=18, fill=(241, 245, 249))
    draw.text((84, 836), "🔒 Private Recipe", font=get_font(20, bold=True), fill=(30, 41, 59))
    draw.text((84, 874), "Only visible on your device. Never shared.", font=get_font(16), fill=(100, 116, 139))
    # Switch on
    draw.rounded_rectangle([sw - 140, 840, sw - 86, 876], radius=18, fill=(230, 74, 25))
    draw.ellipse([sw - 110, 844, sw - 90, 872], fill=(255, 255, 255))

    # Toggle mockup 2
    draw.rounded_rectangle([60, 950, sw - 60, 1080], radius=18, fill=(255, 243, 224))
    draw.text((84, 986), "🌍 Community Recipe", font=get_font(20, bold=True), fill=(230, 74, 25))
    draw.text((84, 1024), "Published to Firebase for all food lovers.", font=get_font(16), fill=(100, 116, 139))
    draw.rounded_rectangle([sw - 140, 990, sw - 86, 1026], radius=18, fill=(203, 213, 225))
    draw.ellipse([sw - 136, 994, sw - 116, 1022], fill=(255, 255, 255))

    draw_bottom_nav(draw, sw, sh, active_idx=3)
    return img

# --- COMPOSITION FUNCTION ---
def compose_screenshot(output_path, bg_c1, bg_c2, badge_text, title_text, subtitle_text, screen_img):
    canvas = create_gradient(W, H, bg_c1, bg_c2)
    draw = ImageDraw.Draw(canvas)

    # Header badge pill
    badge_font = get_font(22, bold=True)
    badge_w = int(draw.textlength(badge_text, font=badge_font)) + 40
    bx = (W - badge_w) // 2
    draw.rounded_rectangle([bx, 80, bx + badge_w, 126], radius=23, fill=(255, 255, 255, 40), outline=(255, 255, 255), width=2)
    draw.text((W // 2, 103), badge_text, font=badge_font, fill=(255, 255, 255), anchor="mm")

    # Big Title
    title_font = get_font(52, bold=True)
    draw.text((W // 2, 180), title_text, font=title_font, fill=(255, 255, 255), anchor="mm")

    # Subtitle
    sub_font = get_font(28)
    draw.text((W // 2, 245), subtitle_text, font=sub_font, fill=(255, 243, 224), anchor="mm")

    # Phone mockup frame
    phone_w, phone_h = 750, 1480
    phone_x = (W - phone_w) // 2
    phone_y = 360
    draw_phone_frame(canvas, phone_x, phone_y, phone_w, phone_h, screen_img)

    canvas.save(output_path, "PNG", optimize=True)
    print("Saved:", output_path)

out_dir = "/home/sunbeam/Documents/MyRecipeApp"
print("Generating Screenshot 1...")
compose_screenshot(
    f"{out_dir}/phone_screenshot_1.png",
    (230, 74, 25), (255, 138, 101),
    "RECIPE STUDIO",
    "Discover & Cook Delicious Recipes",
    "Instant search, curated categories & 5-star ratings",
    generate_screen1()
)

print("Generating Screenshot 2...")
compose_screenshot(
    f"{out_dir}/phone_screenshot_2.png",
    (30, 41, 59), (71, 85, 105),
    "SMART COOKING TIMER",
    "Voice & Haptic Step Timers",
    "Precision countdowns so your meals never burn",
    generate_screen2()
)

print("Generating Screenshot 3...")
compose_screenshot(
    f"{out_dir}/phone_screenshot_3.png",
    (13, 148, 136), (20, 184, 166),
    "PORTION CONTROL",
    "Dynamic Ingredient Scaler",
    "Scale servings for 2, 4, or 10 guests with one tap",
    generate_screen3()
)

print("Generating Screenshot 4...")
compose_screenshot(
    f"{out_dir}/phone_screenshot_4.png",
    (124, 58, 237), (167, 139, 250),
    "SMART GROCERY & PRIVACY",
    "Offline Shopping & Private Recipes",
    "Organize grocery lists & keep your secret recipes safe",
    generate_screen4()
)
print("ALL 4 SCREENSHOTS GENERATED SUCCESSFULLY!")
