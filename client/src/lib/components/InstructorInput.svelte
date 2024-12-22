<script>
	import { onMount } from 'svelte';
	import { user } from '$lib/store.js';
	import { notifier } from '@beyonk/svelte-notifications';

	let { wcfcId = $bindable() } = $props();

    let instructors = $state([]);
    let instructor = $state();

    let files = $state(null);

	let admin = $state(false);
	let newinstructor = $state(true);

    // instructor information
	let fname = $state(null);
	let lname = $state(null);
	let email = $state(null);
	let active = $state(true);
	let note = $state(null);

	onMount(async () => {
		admin = $user.admin;
		if (wcfcId) loadInstructor();
	});

	async function loadInstructor() {
		if (wcfcId) {
			const response = await fetch('/api/instructor/' + wcfcId, {
				withCredentials: true
			});
			if (response.ok) {
				let instructor = await response.json();
                console.log(instructor);

				fname = instructor.firstName;
				lname = instructor.lastName;
				email = instructor.email;

				active = instructor.active;
				note = instructor.note;
				newinstructor = false;
			} else {
				notifier.info('Creating new instructor');
				clearInstructor(false);
			}
		}
	}

    async function createInstructor() {
        // Validate that we have all the _required_ information
        if (wcfcId === null || fname === null || lname === null || email === null ) {
            notifier.danger('WCFC Member ID, first name, last name, start, and email are required.');
        } else {
            const json = createInstructorData();
            const response = await fetch('/api/instructor', {
                method: 'post',
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(json)
            });
            if (response.ok) {
                notifier.success('Instructor created.');
                clearInstructor(true);
            } else {
                console.log(response);
                notifier.danger('Instructor creation failed.');
            }
        }
    }

	async function updateInstructor() {
        // Validate that we have all the _required_ information
		console.log(wcfcId);
		console.log(fname);
		console.log(lname);
		console.log(email);
		
		if (wcfcId === null || fname === null || lname === null || email === null ) {
            notifier.danger('WCFC Member ID, first name, last name, start, and email are required.');
        } else {
            const json = createInstructorData();
            const response = await fetch('/api/instructor', {
                method: 'put',
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(json)
            });
            if (response.ok) {
                notifier.success('Instructor updated.');
                clearInstructor(true);
            } else {
                console.log(response);
                notifier.danger('Instructor update failed.');
            }
        }
	}

    function createInstructorData() {
        const data = {}

        if (wcfcId !== null) data['wcfcId'] = wcfcId;
        if (fname !== null) data['fname'] = fname;
        if (lname !== null)  data['lname'] = lname;
        if (email !== null)  data['email'] = email;
        if (active !== null)  data['active'] = active;
        if (note !== null)  data['note'] = note;

        console.log('data : ', data);

        return data;
    }

	function clearInstructor(clearId) {
		console.log('clearInstructor()');
		fname = null;
		lname = null;
		email = null;
		active = true;
		note = null;
		newinstructor = true;
        if (clearId === true) wcfcId = null;
        instructor = null;
	}

	function handleKeydown(e) {
		if (!e) e = window.event;
		var keyCode = e.code || e.key;
		if (keyCode == 'Enter' || keyCode == 'NumpadEnter' || keyCode == 'Tab') {
			loadInstructor();
		}
	}

</script>

{#if $user && admin === true}
	<div class="member">
		WCFC Id : <input id=wcfcId bind:value={wcfcId} onkeydown={(e) => handleKeydown(e)} />
	</div>
{/if}

<div>
	<table>
		<tbody>
			<tr><td>First Name :</td><td><input name="firstName" bind:value={fname} /></td></tr>
			<tr><td>Last Name :</td><td><input name="lastName" bind:value={lname} /></td></tr>
			<tr><td>Email Address :</td><td><input name="email" bind:value={email} /></td></tr>
			<tr><td>Active instructor :</td>
				<td><input type="checkbox" bind:checked={active} /></td>
			</tr>
			<tr>
				<td class="note">Note : </td>
				<td colspan="3"><textarea bind:value={note} rows="4" cols="50"></textarea></td>
			</tr>
		</tbody>
	</table>
	{#if newinstructor === true}
		<button disabled={wcfcId === null} onclick={() => {createInstructor(); }}>
            Create New Instructor
        </button>
	{:else}
		<button onclick={() => {updateInstructor()}}>
            Update Existing Instructor
        </button>
	{/if}
	<button onclick={() => {wcfcId = null;clearInstructor(true);}}>
        Clear/cancel Instructor
    </button>
</div>

<style>
	button {
		margin-top: 20px;
	}
	.member {
		margin-bottom: 20px;
	}
	.note {
		vertical-align: top;
	}
</style>
