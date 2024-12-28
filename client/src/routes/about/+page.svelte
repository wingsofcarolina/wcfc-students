<script>
import { onMount } from 'svelte';
import { getUser } from '$lib/common.js'

let version = "N/A";

onMount(async () => {
});


</script>

<svelte:head>
	<title>About</title>
</svelte:head>

<h1>About</h1>

<p>
	The WCFC Student Statistics server has been created to collect
	student start and completion information. This is in an attempt to, over
	time, characterize hours and calendar timeframes needed to complete the 
	private pilot training. At this time we have only anecdotal information 
	and desire something more concrete.
</p>

<p> This tool is built by Dwight Frye (dfrye@planez.co) using the <i>Svelte</i>
	JavaScript framework. The back-end is  built using the Java <i>DropWizard</i>
	restful server framework. Both are delivered as a unit in a single <i>Docker</i>
	container. The database is <i>MongoDB</i>, accessed from Java using the
	<i>Morphia</i> library.
</p>
