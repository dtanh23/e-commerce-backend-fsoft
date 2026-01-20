-- =====================================================
-- E-Commerce Backend System - Seed Data
-- Version: V2
-- Description: Insert sample data for development/testing
-- =====================================================

-- 1. Categories
INSERT INTO category (name, slug) VALUES
    ('Áo Thun', 'ao-thun'),
    ('Hoodie', 'hoodie'),
    ('Quần Jeans', 'quan-jeans'),
    ('Phụ Kiện', 'phu-kien');

-- 2. Products
INSERT INTO product (category_id, name, slug, description, base_price, is_active) VALUES
    (1, 'Áo Thun Rồng Limited Edition', 'ao-thun-rong-limited', 
     'Áo thun cotton 100%, in hình rồng phong cách streetwear. Limited Edition chỉ có 100 chiếc.', 
     450000, true),
    
    (1, 'Áo Thun Basic Logo', 'ao-thun-basic-logo', 
     'Áo thun basic với logo Hung Hypebeast. Phù hợp mặc hàng ngày.', 
     250000, true),
    
    (2, 'Hoodie Oversize Street', 'hoodie-oversize-street', 
     'Hoodie oversize chất nỉ bông dày, ấm áp. Phong cách đường phố.', 
     650000, true),
    
    (2, 'Hoodie Zip Premium', 'hoodie-zip-premium', 
     'Hoodie có khóa kéo, chất liệu premium. Logo thêu cao cấp.', 
     750000, true),
    
    (3, 'Quần Jeans Rách Gối', 'quan-jeans-rach-goi', 
     'Quần jeans rách gối phong cách, chất vải denim cao cấp.', 
     550000, true),
    
    (4, 'Nón Snapback Logo', 'non-snapback-logo', 
     'Nón snapback với logo Hung Hypebeast thêu nổi.', 
     180000, true);

-- 3. Product Images
INSERT INTO product_image (product_id, url, display_order) VALUES
    (1, 'https://placehold.co/600x800/1a1a2e/ffffff?text=Dragon+Tee+Front', 0),
    (1, 'https://placehold.co/600x800/1a1a2e/ffffff?text=Dragon+Tee+Back', 1),
    (2, 'https://placehold.co/600x800/2d2d44/ffffff?text=Basic+Logo+Tee', 0),
    (3, 'https://placehold.co/600x800/3d3d5c/ffffff?text=Oversize+Hoodie', 0),
    (4, 'https://placehold.co/600x800/4d4d73/ffffff?text=Zip+Hoodie', 0),
    (5, 'https://placehold.co/600x800/5d5d8a/ffffff?text=Ripped+Jeans', 0),
    (6, 'https://placehold.co/600x800/6d6da1/ffffff?text=Snapback', 0);

-- 4. Product Variants
-- Áo Thun Rồng (ID: 1)
INSERT INTO product_variant (product_id, sku, size, color, price, stock_quantity) VALUES
    (1, 'ATR-S-DEN', 'S', 'Đen', 450000, 5),
    (1, 'ATR-M-DEN', 'M', 'Đen', 450000, 10),
    (1, 'ATR-L-DEN', 'L', 'Đen', 450000, 8),
    (1, 'ATR-XL-DEN', 'XL', 'Đen', 470000, 3),
    (1, 'ATR-M-TRANG', 'M', 'Trắng', 450000, 6),
    (1, 'ATR-L-TRANG', 'L', 'Trắng', 450000, 4);

-- Áo Thun Basic (ID: 2)
INSERT INTO product_variant (product_id, sku, size, color, price, stock_quantity) VALUES
    (2, 'ATB-S-DEN', 'S', 'Đen', 250000, 20),
    (2, 'ATB-M-DEN', 'M', 'Đen', 250000, 25),
    (2, 'ATB-L-DEN', 'L', 'Đen', 250000, 15),
    (2, 'ATB-M-TRANG', 'M', 'Trắng', 250000, 18),
    (2, 'ATB-L-TRANG', 'L', 'Trắng', 250000, 12);

-- Hoodie Oversize (ID: 3)
INSERT INTO product_variant (product_id, sku, size, color, price, stock_quantity) VALUES
    (3, 'HOS-M-DEN', 'M', 'Đen', 650000, 8),
    (3, 'HOS-L-DEN', 'L', 'Đen', 650000, 10),
    (3, 'HOS-XL-DEN', 'XL', 'Đen', 680000, 5),
    (3, 'HOS-L-XAM', 'L', 'Xám', 650000, 7);

-- Hoodie Zip (ID: 4)
INSERT INTO product_variant (product_id, sku, size, color, price, stock_quantity) VALUES
    (4, 'HZP-M-DEN', 'M', 'Đen', 750000, 6),
    (4, 'HZP-L-DEN', 'L', 'Đen', 750000, 8),
    (4, 'HZP-XL-DEN', 'XL', 'Đen', 780000, 4);

-- Quần Jeans (ID: 5)
INSERT INTO product_variant (product_id, sku, size, color, price, stock_quantity) VALUES
    (5, 'QJR-29', '29', 'Xanh đậm', 550000, 10),
    (5, 'QJR-30', '30', 'Xanh đậm', 550000, 12),
    (5, 'QJR-31', '31', 'Xanh đậm', 550000, 8),
    (5, 'QJR-32', '32', 'Xanh đậm', 550000, 6);

-- Nón Snapback (ID: 6) - No size variants
INSERT INTO product_variant (product_id, sku, size, color, price, stock_quantity) VALUES
    (6, 'NSB-DEN', NULL, 'Đen', 180000, 30),
    (6, 'NSB-TRANG', NULL, 'Trắng', 180000, 25);

-- =====================================================
-- Summary:
-- Categories: 4
-- Products: 6
-- Product Images: 7
-- Product Variants: 26
-- Total Stock: ~250 items
-- =====================================================
