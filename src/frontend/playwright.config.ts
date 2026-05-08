import { defineConfig, devices } from '@playwright/test';

export default defineConfig({
  testDir: './tests',
  timeout: 30000,
  retries: 1,
  fullyParallel: true,

  projects: [

    // ============================================================
    // AUTH SETUP
    // Logs in once and saves authenticated session state
    // ============================================================

    {
      name: 'setup',

      testMatch: /auth\.setup\.ts/,

      use: {
        // Required for GitHub Actions because CI certificates
        // are self-signed and not trusted by the browser
        ignoreHTTPSErrors: true,
      },
    },

    // ============================================================
    // CHROMIUM
    // ============================================================

    {
      name: 'chromium',

      dependencies: ['setup'],

      use: {
        ...devices['Desktop Chrome'],

        // Reuse authenticated session from setup project
        storageState: 'playwright/.auth/user.json',

        // Ignore self-signed HTTPS certificates in CI
        ignoreHTTPSErrors: true,
      },

      testMatch: /e2e\.spec\.ts/,
    },

    // ============================================================
    // FIREFOX
    // ============================================================

    {
      name: 'firefox',

      dependencies: ['setup'],

      use: {
        ...devices['Desktop Firefox'],

        storageState: 'playwright/.auth/user.json',

        ignoreHTTPSErrors: true,
      },

      testMatch: /e2e\.spec\.ts/,
    },

    // ============================================================
    // WEBKIT / SAFARI
    // ============================================================

    {
      name: 'webkit',

      dependencies: ['setup'],

      use: {
        ...devices['Desktop Safari'],

        storageState: 'playwright/.auth/user.json',

        ignoreHTTPSErrors: true,
      },

      testMatch: /e2e\.spec\.ts/,
    },
  ],
});