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
	and desire something more concrete. Additionally, we will be noting the 
	number of flights needed to get to a pilot certificate as well as the 
	minimum and maximum values for items such as number of flights, calendar 
	time to complete, and flight hours to complete.
</p>

<p>
	For this to work we require a small amount of help from the instructors. Each
	instructor should report the following to Sue Davis as these few milestones
	are reached. They are :
</p>
	<ul>
		<li>Date when a student starts, and any training hours already logged.</li>
		<li>Date when a student solos, and number of training hours at that point.</li>
		<li>Date when a student passes their checkride, and number of training hours at that point.</li>
	</ul>
<p>
	With this information, once a student passes their checkride, we can then pull
	the flight records for the student from MyFBO and can mark them as completed. 
	Those data points will then be incorporated into the overall statistics for 
	student performance.
</p>

<p> This tool is built by Dwight Frye (dfrye@planez.co) using the <i>Svelte</i>
	JavaScript framework. The back-end is  built using the Java <i>DropWizard</i>
	restful server framework. Both are delivered as a unit in a single <i>Docker</i>
	container. The database is <i>MongoDB</i>, accessed from Java using the
	<i>Morphia</i> library.
</p>
