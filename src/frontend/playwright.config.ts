import { defineConfig, devices } from '@playwright/test';

export default defineConfig({
  testDir: './tests',
  timeout: 30000,
  retries: 1,
  fullyParallel: true,

  projects: [

    {
      name: 'chromium',

      use: {
        ...devices['Desktop Chrome'],
        ignoreHTTPSErrors: true,
      },

      testMatch: /e2e\.spec\.ts/,
    },

    {
      name: 'firefox',

      use: {
        ...devices['Desktop Firefox'],
        ignoreHTTPSErrors: true,
      },

      testMatch: /e2e\.spec\.ts/,
    },

    {
      name: 'webkit',

      use: {
        ...devices['Desktop Safari'],
        ignoreHTTPSErrors: true,
      },

      testMatch: /e2e\.spec\.ts/,
    },
  ],
});