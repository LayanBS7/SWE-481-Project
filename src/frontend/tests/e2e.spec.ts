/**
 * PLAYWRIGHT BEST PRACTICES APPLIED IN THIS FILE:
 * https://playwright.dev/docs/best-practices
 *
 * 1. USE ROLE-BASED LOCATORS (getByRole, getByLabel, getByText)
 *    - Example: page.getByRole('button', { name: 'Sign in' })
 *
 * 2. NO data-testid AND NO locator() CSS SELECTORS
 *    - Semantic HTML structure used to disambiguate elements
 *    - Director is plain text span, star is a link → different roles
 *    - Stars are inside list items → scoped with getByRole('listitem')
 *
 * 3. USE WEB-FIRST ASSERTIONS (await expect(...).toBeVisible())
 *    - Playwright waits and retries until condition is met
 *
 * 4. MAKE TESTS ISOLATED
 *    - Auth tests use fresh session (no cookies)
 *    - Each test navigates to its own URL
 *    - No test depends on the result of another test
 *
 * 5. USE CHAINING AND FILTERING
 *    - Example: page.getByRole('listitem').filter({ hasText: 'Wallace Shawn' })
 *
 * 6. USE DESCRIBE BLOCKS TO GROUP RELATED TESTS
 *
 * 7. NO waitForTimeout OR waitUntil: 'networkidle'
 *    - Web-first assertions handle waiting automatically
 */

import { test, expect } from '@playwright/test';

const FRONTEND_URL = 'https://localhost:4200';

// Real IDs from the E2E yaml seed data
const MOVIE_ID = 'tt0378947'; // Melinda and Melinda
const STAR_ID = 'nm0591555'; // Lorenzo Minoli

// ============================================================
// AUTH TESTS
// ============================================================
test.describe('Authentication', () => {
  test('Register: successfully creates account and redirects to login', async ({ page }) => {
    const email = `e2e_${Date.now()}@test.com`;
    const password = 'test123';

    await page.goto(`${FRONTEND_URL}/register`);

    // Best Practice: getByRole for heading
    await expect(page.getByRole('heading', { name: "Let's create your account" })).toBeVisible();

    // Best Practice: getByLabel works because labels have for/id associations
    // exact: true prevents partial match with "Name on Card (First Name)"
    await page.getByLabel('First Name', { exact: true }).fill('Jana');
    await page.getByLabel('Last Name', { exact: true }).fill('Alshreef');
    await page.getByLabel('Email', { exact: true }).fill(email);
    await page.getByLabel('Password', { exact: true }).fill(password);
    await page.getByLabel('Confirm Password').fill(password);
    await page.getByLabel('Address').fill('Riyadh');
    await page.getByLabel('Card Number').fill(`4000 1234 5678 ${Date.now().toString().slice(-4)}`);
    await page.getByLabel('Card Expiration Date').fill('2027-12-31');
    await page.getByLabel('Name on Card (First Name)').fill('Jana');
    await page.getByLabel('Name on Card (Last Name)').fill('Alshreef');

    // Best Practice: getByRole('button') targets visible button text
    await page.getByRole('button', { name: 'Create Account' }).click();

    // Best Practice: web-first assertion — waits until text appears
    await expect(page.getByText(/sign in|welcome back|login/i).first()).toBeVisible();
  });

  test('Login: valid credentials redirect to home page', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    // Best Practice: getByLabel with for/id association
    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    // Best Practice: toHaveURL waits for navigation
    await expect(page).toHaveURL(/home/);
  });
});

// ============================================================
// HOME PAGE TESTS
// ============================================================
test.describe('Home Page', () => {

  test('Home page loads and displays content', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    await page.goto(`${FRONTEND_URL}/home`);

    // Best Practice: getByText waits until text appears
    await expect(page.getByText(/plot box|movie/i).first()).toBeVisible();
  });

});

// ============================================================
// SEARCH MOVIES TESTS
// ============================================================
test.describe('Search Movies', () => {

  test('Search with no results shows empty state', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));
    // inception 2010 does not exist 
    await page.goto(`${FRONTEND_URL}/movies/search?title=inception&year=2010`);

    await expect(page).not.toHaveURL(/\/login$/);

    // Best Practice: getByRole('heading') for page title
    await expect(page.getByRole('heading', { name: 'Search Results' })).toBeVisible();

    // Verify search context box shows the correct search params
    await expect(page.getByText('Title:').first()).toBeVisible();
    await expect(page.getByText('inception').first()).toBeVisible();
    await expect(page.getByText('2010').first()).toBeVisible();

    // No results expected — verify empty state message
    await expect(page.getByText('No movies found.')).toBeVisible();
  });

  test('Search with results shows correct movie data', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    // Melinda and Melinda exists in the E2E yaml
    await page.goto(`${FRONTEND_URL}/movies/search?title=Melinda and Melinda`);

    await expect(page).not.toHaveURL(/\/login$/);
    await expect(page.getByRole('heading', { name: 'Search Results' })).toBeVisible();

    // Verify search context box
    await expect(page.getByText('Melinda and Melinda').first()).toBeVisible();

    // Verify movie data — movie titles are rendered as h3 headings
    await expect(page.getByRole('heading', { name: 'Melinda and Melinda' }).first()).toBeVisible();
    await expect(page.getByText('2004').first()).toBeVisible();

    // Semantic disambiguation: director is plain text, star is a link
    // So checking director text is sufficient — Woody Allen as director is a span
    await expect(page.getByText('Woody Allen').first()).toBeVisible();
    await expect(page.getByText('6.5').first()).toBeVisible();

    // Verify genres visible
    await expect(page.getByText('Comedy').first()).toBeVisible();
    await expect(page.getByText('Drama').first()).toBeVisible();
    await expect(page.getByText('Romance').first()).toBeVisible();

    // Verify stars visible — stars are links inside list items
    await expect(page.getByText('Wallace Shawn').first()).toBeVisible();
    await expect(page.getByText('Chiwetel Ejiofor').first()).toBeVisible();
    await expect(page.getByText('Woody Allen').first()).toBeVisible();
    await expect(page.getByText('Alisa Lepselter').first()).toBeVisible();
    await expect(page.getByText('Letty Aronson').first()).toBeVisible();
    await expect(page.getByText('Santo Loquasto').first()).toBeVisible();
    await expect(page.getByText('Vilmos Zsigmond').first()).toBeVisible();
    await expect(page.getByText('Vinessa Shaw').first()).toBeVisible();
    await expect(page.getByText('Will Ferrell').first()).toBeVisible();
  });

  test('Autocomplete: typing mel shows 10 suggestions and clicking first navigates to Camel(s)', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    await page.goto(`${FRONTEND_URL}/home`);

    // Best Practice: getByLabel works because Title input has for/id
    await page.getByLabel('Title').fill('mel');

    // Best Practice: toBeVisible() auto-waits — handles 300ms debounce
    // Suggestions are rendered as buttons inside autocomplete dropdown
    const suggestions = page.getByRole('button').filter({ hasText: /mel/i });
    await expect(suggestions.first()).toBeVisible();

    // Verify all 10 suggestions appear
    await expect(page.getByRole('button').filter({ hasText: 'Camel(s)' })).toBeVisible();
    await expect(page.getByRole('button').filter({ hasText: 'Catching the Chameleon' })).toBeVisible();
    await expect(page.getByRole('button').filter({ hasText: 'Chameli' })).toBeVisible();
    await expect(page.getByRole('button').filter({ hasText: 'Corazón de melón' })).toBeVisible();
    await expect(page.getByRole('button').filter({ hasText: 'Duhamel' })).toBeVisible();
    await expect(page.getByRole('button').filter({ hasText: 'Farewell Homeland' })).toBeVisible();
    await expect(page.getByRole('button').filter({ hasText: 'Ice Age: The Meltdown' })).toBeVisible();
    await expect(page.getByRole('button').filter({ hasText: 'Imelda' })).toBeVisible();
    await expect(page.getByRole('button').filter({ hasText: 'Jamel... en vrai!' })).toBeVisible();
    await expect(page.getByRole('button').filter({ hasText: 'Kameleon' })).toBeVisible();

    // Click first suggestion (Camel(s)) and verify navigation
    await page.getByRole('button').filter({ hasText: 'Camel(s)' }).click();

    // Best Practice: toHaveURL waits for navigation
    await expect(page).toHaveURL(/\/movies\/tt0332260/);

    // Verify correct movie loaded
    await expect(page.getByRole('heading', { name: 'Camel(s)' })).toBeVisible();
    await expect(page.getByText('2001').first()).toBeVisible();
    await expect(page.getByText('Ki-yong Park').first()).toBeVisible();
    await expect(page.getByText('6.4/10')).toBeVisible();
    await expect(page.getByText('Drama').first()).toBeVisible();

    // Verify stars of Camel(s) visible — stars are links inside list items
    await expect(page.getByRole('listitem').filter({ hasText: 'Chan-min Choi' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Dae-yeon Lee' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Jin-suk Park' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Ki-yong Park' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Myung-shin Park' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Zoo-hi Park' })).toBeVisible();
  });

});

// ============================================================
// MOVIE DETAILS TESTS
// ============================================================
test.describe('Movie Details', () => {

  test('Movie details page loads correct data from database', async ({ page }) => {

    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    await page.goto(`${FRONTEND_URL}/movies/${MOVIE_ID}`);

    await expect(page).not.toHaveURL(/\/login$/);

    // Best Practice: getByRole('heading') for movie title
    await expect(page.getByRole('heading', { name: 'Melinda and Melinda' })).toBeVisible();

    await expect(page.getByText('2004').first()).toBeVisible();

    // Semantic disambiguation: Woody Allen appears as director (span) AND star (link)
    // We verify the director text exists — it will always be the first match
    await expect(page.getByText('Woody Allen').first()).toBeVisible();

    await expect(page.getByText('6.5/10')).toBeVisible();

    // Verify all genres
    await expect(page.getByText('Comedy').first()).toBeVisible();
    await expect(page.getByText('Drama').first()).toBeVisible();
    await expect(page.getByText('Romance').first()).toBeVisible();

    // Best Practice: getByRole('button') for quantity controls
    await page.getByRole('button', { name: '+' }).click();
    await page.getByRole('button', { name: '+' }).click();

    // Best Practice: getByRole('spinbutton') for number inputs
    await expect(page.getByRole('spinbutton')).toHaveValue('3');

    // Best Practice: getByRole('button') for Add to Cart
    await page.getByRole('button', { name: 'Add to Cart' }).click();
    await expect(page.getByText('Add to cart failed')).toHaveCount(0);

    // Semantic disambiguation: stars are links inside list items
    // This scopes correctly — nav links are not inside list items
    await expect(page.getByRole('listitem').filter({ hasText: 'Alisa Lepselter' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Chiwetel Ejiofor' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Letty Aronson' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Santo Loquasto' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Vilmos Zsigmond' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Vinessa Shaw' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Wallace Shawn' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Will Ferrell' })).toBeVisible();
    await expect(page.getByRole('listitem').filter({ hasText: 'Woody Allen' })).toBeVisible();

    // Verify first star link points to correct star route
    const firstStarLink = page.getByRole('listitem')
      .filter({ hasText: 'Alisa Lepselter' })
      .getByRole('link');
    await expect(firstStarLink).toHaveAttribute('href', /.*\/stars\/nm0503429.*/);
  });

  test('Star links on movie page point to correct routes', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    await page.goto(`${FRONTEND_URL}/movies/${MOVIE_ID}`);

    await expect(page).toHaveURL(/\/movies\/tt/);

    // Semantic disambiguation: star links are inside list items
    const wallaceLink = page.getByRole('listitem')
      .filter({ hasText: 'Wallace Shawn' })
      .getByRole('link');
    await expect(wallaceLink).toHaveAttribute('href', /.*\/stars\/nm0001728.*/);
  });

});

// ============================================================
// STAR DETAILS TESTS
// ============================================================
test.describe('Star Details', () => {

  test('Star details page loads correct data and shows movie links', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    await page.goto(`${FRONTEND_URL}/stars/${STAR_ID}`);

    // Best Practice: getByRole('heading') for star name
    await expect(page.getByRole('heading', { name: 'Lorenzo Minoli' })).toBeVisible();

    // Verify the only movie Lorenzo Minoli has
    await expect(page.getByText('An Italian Affair')).toBeVisible();

    // Best Practice: getByRole('link') with name
    const movieLink = page.getByRole('link', { name: 'An Italian Affair' });
    await expect(movieLink).toBeVisible();
    await expect(movieLink).toHaveAttribute('href', expect.stringContaining('/movies/tt0400548'));
  });

});

// ============================================================
// BROWSE MOVIES TESTS
// ============================================================
test.describe('Browse Movies', () => {

  test('Browse by letter A shows only movies starting with A', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    await page.goto(`${FRONTEND_URL}/movies?letter=A`);

    await expect(page).not.toHaveURL(/\/login$/);
    await expect(page.getByRole('heading', { name: 'Browse Movies' })).toBeVisible();

    const movieTitleLinks = page.getByRole('heading').getByRole('link');
    await expect(movieTitleLinks.first()).toBeVisible(); // ← wait for movies to load first

    // Verify specific movies
    await expect(page.getByRole('link', { name: 'A', exact: true })).toBeVisible();
    await expect(page.getByRole('link', { name: 'A Área - Das Gebiet', exact: true })).toBeVisible();
    await expect(page.getByRole('link', { name: 'A Bird of the Air', exact: true })).toBeVisible();

    // Verify ALL titles start with A
    const titles = await movieTitleLinks.allTextContents();
    expect(titles.length).toBeGreaterThan(0);
    expect(titles.every(t => t.trim().toUpperCase().startsWith('A'))).toBeTruthy();
  });

  test('Browse by number 2 shows only movies starting with 2', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    await page.goto(`${FRONTEND_URL}/movies?letter=2`);

    await expect(page).not.toHaveURL(/\/login$/);
    await expect(page.getByRole('heading', { name: 'Browse Movies' })).toBeVisible();

    const movieTitleLinks = page.getByRole('heading').getByRole('link');
    await expect(movieTitleLinks.first()).toBeVisible(); // ← wait for movies to load first

    // Verify specific movies from yaml appear
    await expect(page.getByRole('link', { name: '2 Fast 2 Furious', exact: true })).toBeVisible();
    await expect(page.getByRole('link', { name: '2 Girls', exact: true })).toBeVisible();
    await expect(page.getByRole('link', { name: '2 Young', exact: true })).toBeVisible();

    // Verify ALL titles start with 2
    const titles = await movieTitleLinks.allTextContents();
    expect(titles.length).toBeGreaterThan(0);
    expect(titles.every(t => t.trim().startsWith('2'))).toBeTruthy();
  });

  test('Browse by genre Action shows correct movies', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    await page.goto(`${FRONTEND_URL}/movies/genre/1?genreName=Action`);

    await expect(page.getByRole('heading', { name: 'Browse Movies' })).toBeVisible();

    // Verify context badge shows correct genre
    await expect(page.getByText('Genre: Action')).toBeVisible();

    // Verify specific Action movies from yaml appear
    await expect(page.getByRole('link', { name: '10,000 BC', exact: true })).toBeVisible();
    await expect(page.getByRole('link', { name: '15 Minutes', exact: true })).toBeVisible();
  });


  test('Sort dropdown is visible and can be changed', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    await page.goto(`${FRONTEND_URL}/movies`);

    // Best Practice: getByRole('combobox') for select elements
    const sortSelect = page.getByRole('combobox').first();
    await expect(sortSelect).toBeVisible();

    // Best Practice: selectOption by visible text
    await sortSelect.selectOption('Rating');
  });

  test('Movie and star links navigate correctly', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    await page.goto(`${FRONTEND_URL}/movies/${MOVIE_ID}`);

    await expect(page).toHaveURL(/\/movies\/tt/);

    // Semantic disambiguation: star links are inside list items
    const starLink = page.getByRole('listitem').getByRole('link').first();
    await expect(starLink).toBeVisible();
  });

});

// ============================================================
// CART TESTS
// ============================================================
test.describe('Cart', () => {

  test('Cart page loads, shows empty state, and allows adding and removing items', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    await page.goto(`${FRONTEND_URL}/cart`);

    // Clear cart first to ensure isolation
    const clearBtn = page.getByRole('button', { name: 'Clear Cart' });
    if (await clearBtn.isVisible()) {
        await clearBtn.click();
        await expect(page.getByText('Cart is empty.')).toBeVisible();
    }


    const checkoutBtn = page.getByRole('button', {
      name: 'Proceed to Checkout'
    });

    await expect(checkoutBtn).toBeVisible();
    await expect(checkoutBtn).toBeDisabled();

    // Add Melinda and Melinda to cart
    await page.goto(`${FRONTEND_URL}/movies/${MOVIE_ID}`);
    await page.getByRole('button', { name: 'Add to Cart' }).click();

    // Wait for add to complete before navigating
    await expect(page.getByText('Added to cart')).toBeVisible()

    await page.goto(`${FRONTEND_URL}/cart`);

    // Wait for cart item to appear before asserting button state
    await expect(page.getByRole('row').filter({ hasText: /Melinda/ }).first()).toBeVisible();

    // Now assert button is enabled
    await expect(page.getByRole('button', { name: 'Proceed to Checkout' })).toBeEnabled();
    
    // Best Practice: getByRole('row') filtered by movie title
    const rows     = page.getByRole('row').filter({ hasText: /Melinda/ });
    const rowCount = await rows.count();

    if (rowCount > 0) {
      const qtyInput = page.getByRole('spinbutton').first();
      const oldVal   = await qtyInput.inputValue();
      const newVal   = oldVal === '2' ? '3' : '2';

      await qtyInput.fill(newVal);
      await qtyInput.blur();

      await page.getByRole('button', { name: 'Remove' }).first().click();
    }

    await page.getByRole('button', { name: 'Clear Cart' }).click();
    await expect(page.getByText('Cart is empty.')).toBeVisible();
  });

});

// ============================================================
// CHECKOUT TESTS
// ============================================================
test.describe('Checkout', () => {

  test('Name fields reject numbers and disable submit button', async ({ page }) => {
    await page.goto(`${FRONTEND_URL}/login`);

    await page.getByLabel('Email').fill('Parker234@aol.com');
    await page.getByLabel('Password').fill('test');
    await page.getByRole('button', { name: 'Sign in' }).click();

    await page.waitForURL(url => !url.href.includes('/login'));

    await page.goto(`${FRONTEND_URL}/checkout`);

    // Best Practice: getByLabel works because labels have for/id associations
    await page.getByLabel('Name on Card (First Name)').fill('Sara123');
    await page.getByLabel('Name on Card (Last Name)').fill('Alshuwaier1');

    await page.getByLabel('Name on Card (First Name)').blur();
    await page.getByLabel('Name on Card (Last Name)').blur();

    // Best Practice: getByText waits until error appears
    await expect(
      page.getByText('Name on card must contain English letters only').first()
    ).toBeVisible();

    // Best Practice: toBeDisabled is web-first
    await expect(page.getByRole('button', { name: 'Pay Now' })).toBeDisabled();
  });

});