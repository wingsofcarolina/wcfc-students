
<script>
  import { page } from '$app/stores';
  import { user } from '$lib/store.js'
  import { goto } from "$app/navigation";
  import { NotificationDisplay, notifier } from '@beyonk/svelte-notifications'

  const home = async () => {
    goto('/');
  }

  const login = async () => {
    goto('/login');
  }

	const logout = async () => {
		const response = await fetch( '/api/logout', {
			method: "get",
			withCredentials: true,
      headers: {
				'Accept': 'application/json',
				'Content-Type': 'application/json'
			}
		});
		user.set(null);
		goto('/');
	}

	function username() {
		var value = $user.email.substring(0, $user.email.indexOf('@'));
		return value;
	}
</script>

<div id="banner" class="banner">
  <div class=branding>
    <div class=logo on:click={home.bind()}><img src=/WCFC-logo.jpg alt="WCFC"></div>
    <div class=title>WCFC Student Statistics</div>
  </div>
  {#if $user }
    <div class="log-in-out nav_button" on:click={logout.bind()}>{username()}</div>
  {:else}
    <div class="log-in-out nav_button" on:click={login.bind()}>login</div>
  {/if}
</div>
<div class="nav">
   <div class="left"><a class:selected='{$page.url.pathname === "/statistics/"}' href='/statistics/'>statistics</a></div>
   {#if $user && $user.instructor === true}
   <div class="left"><a class:selected='{$page.url.pathname === "/students/"}' href='/students/'>students</a></div>
   {/if}
    {#if $user && $user.admin === true}
    <div class="left"><a class:selected='{$page.url.pathname === "/manage/"}' href='/manage/'>manage</a></div>
		{/if}    
		<div class="left"><a class:selected='{$page.url.pathname === "/about/"}' href='/about/'>about</a></div>
    <NotificationDisplay />
</div>


<style>
  /* Smartphones ----------- */
  @media only screen and (max-width: 760px) {
    #banner { display: none; }
  }
	.nav {
		border-bottom: 2px solid rgba(9, 63, 182, 0.2);
		font-weight: 300;
		padding: 0 1em;
		height:100%;
		margin: 0;
		background: white;
	}
  .logo {
    float:left;
    padding:10px;
    padding-right:30px;
    cursor: pointer;
  }
  .title {
    float:right;
    margin-top:10px;
  }
  .banner {
    display:inline-block;
    vertical-align: middle;
    font-size: 2em;
    font-weight: 300;
    text-align: top;
    width: 100%;
    background: white;
  }

	/* clearfix */
	.nav::after {
		content: '';
		display: block;
		clear: both;
	}

	.left {
		display: block;
		float: left;
		color: #114444;
		text-decoration: none;
	}
	.selected {
		position: relative;
		display: inline-block;
	}
	.selected::after {
		position: absolute;
		content: '';
		width: calc(100% - 1em);
		height: 2px;
		background-color: #114444;
		display: block;
		bottom: -1px;
	}
	.nav_button {
		text-decoration: none;
		padding: 1em 0.5em;
		display: block;
		cursor: pointer;
	}
  .branding {
    display: inline-block;
  }
  .log-in-out {
    position: relative;
    float: right;
    font-size: 16px;
    font-weight: 300;
    margin-top: 5px;
    margin-right: 15px;
    text-align: top;
  }
  a {
    text-decoration: none;
    padding: 1em 0.5em;
    display: block;
  }
</style>
