/**
 * Project: ProjectWebStorefront
 * Purpose Details: Flyway migration V2 - stocks the PRODUCT table with starter fishing gear so the
 *                  storefront and the admin pages have data the first time the app runs.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
INSERT INTO product (product_name, product_description, product_color, product_size, product_price) VALUES
    ('Lakeside Spinning Rod', 'Medium-power graphite spinning rod with a fast tip for bass and walleye.', 'Graphite Black', '7 ft', 89.99),
    ('Riverbend 3000 Spinning Reel', '8+1 ball-bearing reel with a sealed carbon drag and an aluminum spool.', 'Gunmetal', 'Size 3000', 74.50),
    ('Northline Baitcasting Combo', 'Low-profile baitcasting reel paired with a medium-heavy casting rod.', 'Red', '6 ft 10 in', 129.00),
    ('Creekside Ultralight Rod', 'Sensitive two-piece rod for small spoons and spinners on trout streams.', 'Olive', '5 ft 6 in', 44.99),
    ('Braided Fishing Line 20 lb', 'Eight-strand braid with no stretch and a slick coating for long casts.', 'Moss Green', '300 yd', 24.99),
    ('Fluorocarbon Leader 12 lb', 'Low-visibility leader line with high abrasion resistance around rocks.', 'Clear', '50 yd', 15.49),
    ('Deep Diver Crankbait', 'Hard-body crankbait that dives to 12 ft with a tight, steady wobble.', 'Firetiger', '2.75 in', 8.99),
    ('Soft Plastic Stick Worms', 'Salt-filled stick worms for wacky and Texas rigs. Pack of 20.', 'Watermelon Red', '5 in', 6.49),
    ('Tackle Box Pro 3700', 'Waterproof tackle box with four adjustable 3700-size utility trays.', 'Sand', 'Large', 39.95),
    ('Rubber Mesh Landing Net', 'Fish-friendly rubber net with a telescoping aluminum handle.', 'Black', '20 in hoop', 54.00),
    ('Polarized Fishing Sunglasses', 'Cuts surface glare so you can spot fish and structure in shallow water.', 'Tortoise', 'One Size', 34.99),
    ('Waterproof Fishing Bibs', 'Breathable waterproof bib overalls for cold mornings on the boat.', 'Navy', 'Large', 119.99);
