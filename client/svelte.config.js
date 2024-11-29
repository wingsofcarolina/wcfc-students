import adapter from '@sveltejs/adapter-static';


/** @type {import('@sveltejs/kit').Config} */
const config = {
  kit: {
    trailingSlash: 'always',
    adapter: adapter({
      fallback: '200.html'
    })
  }
};

export default config;
