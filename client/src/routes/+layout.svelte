<script>
	import Nav from "$lib/components/Nav.svelte";
</script>

<Nav />

<main>
	<slot />
</main>
<footer>
	<p>Copyright &copy; 2024, Wings of Carolina</p>
</footer>

<style>
	main {
		position: relative;
		max-width: 56em;
		background-color: white;
		padding: 2em;
		margin: 0 auto;
		box-sizing: border-box;
		margin-bottom: 50px;
		font-size: 16px;
	}
	footer {
		position: fixed;
		left: 0;
		bottom: 0;
		width: 100%;
		background-color: #f9fdfc;
		color: black;
		text-align: center;
		border-top: 2px solid rgba(255, 62, 0, 0.2);
		font-size: 12px;
	}
</style>
