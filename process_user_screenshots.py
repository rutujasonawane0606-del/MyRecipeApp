import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

W, H = 1080, 1920
font_bold = "/usr/share/fonts/truetype/liberation2/LiberationSans-Bold.ttf"
font_reg = "/usr/share/fonts/truetype/liberation2/LiberationSans-Regular.ttf"

def get_font(size, bold=False):
    return ImageFont.truetype(font_bold if bold else font_reg, size)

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

def crop_and_clean_shot(img_path):
    im = Image.open(img_path).convert("RGB")
    w, h = im.size
    # Crop top status bar (around 62px) and bottom nav bar (around 72px)
    return im.crop((0, 62, w, h - 72))

def make_framed_shot(out_path, bg_c1, bg_c2, badge, title, subtitle, raw_img_path):
    canvas = create_gradient(W, H, bg_c1, bg_c2)
    draw = ImageDraw.Draw(canvas)

    # Header badge (crisp outline pill)
    badge_font = get_font(22, bold=True)
    badge_w = int(draw.textlength(badge, font=badge_font)) + 44
    bx = (W - badge_w) // 2
    draw.rounded_rectangle([bx, 58, bx + badge_w, 106], radius=24, outline=(255, 255, 255), width=2)
    draw.text((W // 2, 82), badge, font=badge_font, fill=(255, 255, 255), anchor="mm")

    # Big Title
    title_font = get_font(50, bold=True)
    draw.text((W // 2, 148), title, font=title_font, fill=(255, 255, 255), anchor="mm")

    # Subtitle
    sub_font = get_font(26)
    draw.text((W // 2, 206), subtitle, font=sub_font, fill=(255, 243, 224), anchor="mm")

    # Real Screenshot
    clean_shot = crop_and_clean_shot(raw_img_path)
    
    phone_w = 720
    cw, ch = clean_shot.size
    phone_h = int(phone_w * (ch / cw))
    phone_x = (W - phone_w) // 2
    phone_y = 265

    # Realistic Device Shadow
    shadow = Image.new("RGBA", (phone_w + 64, phone_h + 64), (0, 0, 0, 0))
    s_draw = ImageDraw.Draw(shadow)
    s_draw.rounded_rectangle([32, 32, phone_w + 32, phone_h + 32], radius=46, fill=(0, 0, 0, 110))
    shadow = shadow.filter(ImageFilter.GaussianBlur(24))
    canvas.paste(shadow, (phone_x - 32, phone_y - 16), shadow)

    # Phone Bezel Frame
    draw.rounded_rectangle([phone_x, phone_y, phone_x + phone_w, phone_y + phone_h], radius=44, fill=(24, 28, 36), outline=(68, 76, 92), width=6)

    # Paste inner screen
    border = 8
    sx = phone_x + border
    sy = phone_y + border
    sw = phone_w - (border * 2)
    sh = phone_h - (border * 2)

    screen_resized = clean_shot.resize((sw, sh), Image.LANCZOS)
    screen_mask = Image.new("L", (sw, sh), 0)
    m_draw = ImageDraw.Draw(screen_mask)
    m_draw.rounded_rectangle([0, 0, sw, sh], radius=36, fill=255)
    canvas.paste(screen_resized, (sx, sy), screen_mask)

    canvas.save(out_path, "PNG", optimize=True)
    print("Generated:", out_path)

def make_direct_shot(out_path, raw_img_path):
    clean_shot = crop_and_clean_shot(raw_img_path)
    target_w, target_h = 1080, 2160
    resized = clean_shot.resize((target_w, target_h), Image.LANCZOS)
    resized.save(out_path, "PNG", optimize=True)
    print("Generated direct:", out_path)

out_framed = "/home/sunbeam/Documents/MyRecipeApp/playstore_screenshots"
out_direct = "/home/sunbeam/Documents/MyRecipeApp/playstore_screenshots/direct"
os.makedirs(out_framed, exist_ok=True)
os.makedirs(out_direct, exist_ok=True)

shots_data = [
    (
        "playstore_shot_1_home.png",
        (230, 74, 25), (255, 128, 80),
        "RECIPE STUDIO",
        "Explore & Cook Delicious Recipes",
        "Instant search, category filters & chef favorites",
        "/home/sunbeam/.gemini/antigravity/brain/c19d2d1b-7320-4ec6-9943-f690482a9ab3/user_shots/shot_14.jpg"
    ),
    (
        "playstore_shot_2_details.png",
        (220, 60, 30), (255, 150, 100),
        "PORTION SCALER",
        "Dynamic Servings & Nutrition",
        "Adjust portions for 2, 4 or 8 with auto-scaling",
        "/home/sunbeam/.gemini/antigravity/brain/c19d2d1b-7320-4ec6-9943-f690482a9ab3/user_shots/shot_15.jpg"
    ),
    (
        "playstore_shot_3_timer.png",
        (30, 41, 59), (71, 85, 105),
        "KITCHEN TIMER",
        "Step-by-Step Cooking Timer",
        "Precision countdowns with sound & vibration alerts",
        "/home/sunbeam/.gemini/antigravity/brain/c19d2d1b-7320-4ec6-9943-f690482a9ab3/user_shots/shot_2.jpg"
    ),
    (
        "playstore_shot_4_grocery.png",
        (13, 148, 136), (20, 184, 166),
        "SMART SHOPPING",
        "Offline Grocery Checklist",
        "1-tap ingredient shopping with item strike-through",
        "/home/sunbeam/.gemini/antigravity/brain/c19d2d1b-7320-4ec6-9943-f690482a9ab3/user_shots/shot_5.jpg"
    ),
    (
        "playstore_shot_5_privacy.png",
        (124, 58, 237), (167, 139, 250),
        "RECIPE PRIVACY",
        "Public & Private Recipe Creation",
        "Keep secret recipes private or share with community",
        "/home/sunbeam/.gemini/antigravity/brain/c19d2d1b-7320-4ec6-9943-f690482a9ab3/user_shots/shot_7.jpg"
    ),
    (
        "playstore_shot_6_rating.png",
        (217, 119, 6), (245, 158, 11),
        "RATINGS & REVIEWS",
        "Interactive 5-Star Food Ratings",
        "Rate dishes & discover community top favorites",
        "/home/sunbeam/.gemini/antigravity/brain/c19d2d1b-7320-4ec6-9943-f690482a9ab3/user_shots/shot_10.jpg"
    )
]

print("--- Generating Framed Screenshots ---")
for filename, c1, c2, badge, title, subtitle, src in shots_data:
    make_framed_shot(f"{out_framed}/{filename}", c1, c2, badge, title, subtitle, src)

print("\n--- Generating Direct Full-Bleed Screenshots ---")
direct_files = [
    ("direct_1_home.png", "/home/sunbeam/.gemini/antigravity/brain/c19d2d1b-7320-4ec6-9943-f690482a9ab3/user_shots/shot_14.jpg"),
    ("direct_2_details.png", "/home/sunbeam/.gemini/antigravity/brain/c19d2d1b-7320-4ec6-9943-f690482a9ab3/user_shots/shot_15.jpg"),
    ("direct_3_timer.png", "/home/sunbeam/.gemini/antigravity/brain/c19d2d1b-7320-4ec6-9943-f690482a9ab3/user_shots/shot_2.jpg"),
    ("direct_4_grocery.png", "/home/sunbeam/.gemini/antigravity/brain/c19d2d1b-7320-4ec6-9943-f690482a9ab3/user_shots/shot_5.jpg"),
    ("direct_5_privacy.png", "/home/sunbeam/.gemini/antigravity/brain/c19d2d1b-7320-4ec6-9943-f690482a9ab3/user_shots/shot_7.jpg"),
    ("direct_6_rating.png", "/home/sunbeam/.gemini/antigravity/brain/c19d2d1b-7320-4ec6-9943-f690482a9ab3/user_shots/shot_10.jpg"),
]
for fname, src in direct_files:
    make_direct_shot(f"{out_direct}/{fname}", src)

# Also copy the top 6 framed ones right into /home/sunbeam/Documents/MyRecipeApp/ for 1-click access
for fname, _, _, _, _, _, _ in shots_data:
    src_f = f"{out_framed}/{fname}"
    dst_f = f"/home/sunbeam/Documents/MyRecipeApp/{fname}"
    im = Image.open(src_f)
    im.save(dst_f, "PNG", optimize=True)

print("COPIED ALL 6 TO PROJECT ROOT FOR EASY PICKING!")
