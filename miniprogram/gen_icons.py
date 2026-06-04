import struct, zlib, os

def create_simple_png(width=81, height=81, r=0, g=0, b=0, a=255):
    def make_chunk(chunk_type, data):
        chunk = chunk_type + data
        return struct.pack('>I', len(data)) + chunk + struct.pack('>I', zlib.crc32(chunk) & 0xffffffff)

    sig = b'\x89PNG\r\n\x1a\n'
    ihdr_data = struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0)
    ihdr = make_chunk(b'IHDR', ihdr_data)

    raw_data = b''
    for y in range(height):
        raw_data += b'\x00'
        for x in range(width):
            cx, cy = width // 2, height // 2
            radius = width // 2 - 8
            dx, dy = x - cx, y - cy
            if dx * dx + dy * dy <= radius * radius:
                raw_data += bytes([r, g, b, a])
            else:
                raw_data += bytes([0, 0, 0, 0])

    compressed = zlib.compress(raw_data)
    idat = make_chunk(b'IDAT', compressed)
    iend = make_chunk(b'IEND', b'')

    return sig + ihdr + idat + iend

apps = {
    'user-app': ['home', 'scan', 'order', 'coupon', 'mine'],
    'hospital-app': ['home', 'product', 'sterilization', 'statistics', 'mine'],
    'admin-app': ['home', 'users', 'orders', 'stations', 'mine']
}

base_dir = 'C:/Users/lenovo123456/Desktop/美团猫粮站点平台/miniprogram'

for app, icons in apps.items():
    tab_dir = os.path.join(base_dir, app, 'dist', 'build', 'mp-weixin', 'static', 'tab')
    os.makedirs(tab_dir, exist_ok=True)

    for icon in icons:
        png_normal = create_simple_png(81, 81, r=153, g=153, b=153, a=255)
        with open(os.path.join(tab_dir, f'{icon}.png'), 'wb') as f:
            f.write(png_normal)

        png_active = create_simple_png(81, 81, r=255, g=209, b=0, a=255)
        with open(os.path.join(tab_dir, f'{icon}-active.png'), 'wb') as f:
            f.write(png_active)

    print(f'{app}: created {len(icons) * 2} icons')

print('All TabBar icons created!')
