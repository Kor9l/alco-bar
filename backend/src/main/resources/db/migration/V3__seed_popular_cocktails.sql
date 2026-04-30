insert into app_user (email, display_name, google_subject)
select 'seed.cocktails@local.dev', 'Seed Cocktails', null
where not exists (
    select 1 from app_user where email = 'seed.cocktails@local.dev'
);

insert into brand (name, description, created_by)
select 'Classic Cocktails', 'Popular classic cocktails'
     , (select id from app_user where email = 'seed.cocktails@local.dev')
where not exists (
    select 1 from brand where name = 'Classic Cocktails'
);

insert into product (
    brand_id, name, description, alcohol_type, composition, alcohol_by_volume,
    bitterness_ibu, sugar_g_per_l, aging_months, serving_temperature, country_of_origin
)
select
    (select id from brand where name = 'Classic Cocktails'),
    c.name,
    c.description,
    'COCKTAIL',
    c.composition,
    c.abv,
    null,
    c.sugar_g_per_l,
    null,
    c.serving_temperature,
    c.country_of_origin
from (
    values
      ('Margarita', 'Tequila-based sour cocktail', 'Tequila, Triple Sec, Lime juice', 20.0, 90.0, '5-7 C', 'Mexico'),
      ('Mojito', 'Refreshing rum highball', 'White rum, Lime juice, Sugar, Mint, Soda water', 10.0, 80.0, '4-6 C', 'Cuba'),
      ('Old Fashioned', 'Spirit-forward whiskey cocktail', 'Bourbon or Rye, Sugar, Angostura bitters, Orange peel', 30.0, 25.0, '10-12 C', 'USA'),
      ('Martini', 'Dry gin and vermouth cocktail', 'Gin, Dry vermouth, Lemon twist or Olive', 28.0, 10.0, '6-8 C', 'USA'),
      ('Negroni', 'Bittersweet Italian aperitivo cocktail', 'Gin, Campari, Sweet vermouth', 24.0, 60.0, '8-10 C', 'Italy'),
      ('Daiquiri', 'Classic rum sour cocktail', 'White rum, Lime juice, Sugar syrup', 18.0, 70.0, '5-7 C', 'Cuba'),
      ('Manhattan', 'Whiskey and vermouth classic', 'Rye whiskey, Sweet vermouth, Angostura bitters', 27.0, 35.0, '9-11 C', 'USA'),
      ('Whiskey Sour', 'Citrus whiskey cocktail', 'Whiskey, Lemon juice, Sugar syrup, Egg white optional', 16.0, 65.0, '6-8 C', 'USA'),
      ('Moscow Mule', 'Vodka ginger highball', 'Vodka, Ginger beer, Lime juice', 11.0, 95.0, '4-6 C', 'USA'),
      ('Aperol Spritz', 'Popular low-ABV spritz', 'Aperol, Prosecco, Soda water, Orange slice', 9.0, 85.0, '4-6 C', 'Italy')
) as c(name, description, composition, abv, sugar_g_per_l, serving_temperature, country_of_origin)
where not exists (
    select 1 from product p
    where p.brand_id = (select id from brand where name = 'Classic Cocktails')
      and p.name = c.name
);
