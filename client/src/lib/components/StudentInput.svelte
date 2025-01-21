<script>
	import { onMount } from 'svelte';
	import { createEventDispatcher } from 'svelte';
	import { user } from '$lib/store.js';
	import { notifier } from '@beyonk/svelte-notifications';

	const dispatch = createEventDispatcher();

	let { wcfcId = $bindable() } = $props();

    let instructors = $state([]);
    let instructor = $state();

    let files = $state(null);

	let admin = $state(false);
	let newstudent = $state(true);
	let studentLoaded = $state(false);

    // Student information
	let fname = $state(null);
	let lname = $state(null);
	let startDate = $state(null);
	let startHours = $state(null);
	let soloDate = $state(null);
	let soloHours = $state(null);
	let certificateDate = $state(null);
	let certificateHours = $state(null);
	let active = $state(true);
	let exclude = $state(false);
	let note = $state(null);
	let uploaded = $state(null);

	onMount(async () => {
		admin = $user.admin;
        loadData();
	});

    async function loadData() {
        const response = await fetch('/api/instructors', {
            withCredentials: true
        });
        if (response.ok) {
            let reply = await response.json();
            let list = [];
            reply.forEach(instructor => {
				var name = instructor.firstName + " " + instructor.lastName + (instructor.active ? '' : ' *')
                var entry = {id: instructor.wcfcId, name: name};
                list.push(entry);
            })
            instructors = list;
			if (wcfcId) loadStudent();
        } else {
            notifier.danger('No instructors found!');
        }
	}

	async function loadStudent() {
		if (wcfcId) {
			const response = await fetch('/api/student/' + wcfcId, {
				withCredentials: true
			});
			if (response.ok) {
				let student = await response.json();

				fname = student.firstName;
				lname = student.lastName;

				if (admin === true) {
					startDate = getFormattedDate(student.startDate, true);
				} else {
					startDate = getFormattedDate(student.startDate, false);
				}
				startHours = Math.round((student.startHours + Number.EPSILON) * 100) / 100;

				soloDate = getFormattedDate(student.soloDate, true);
				soloHours = Math.round((student.soloHours + Number.EPSILON) * 100) / 100;

				certificateDate = getFormattedDate(student.certificateDate, true);
				certificateHours = Math.round((student.certificateHours + Number.EPSILON) * 100) / 100;

				active = student.active;
				exclude = student.exclude;
				note = student.note;
				uploaded = student.uploaded;
				instructors.forEach( item => {
					if (item.id == student.instructor.wcfcId) instructor = item;
				})
                files = null;
				newstudent = false;

				studentLoaded = true;
			} else {
				notifier.info('Creating new student');
                clearStudent(false);
			}
		}
	}

    async function createStudent() {
        // Validate that we have all the _required_ information
        if (wcfcId === null || fname === null || lname === null || startDate === null || instructor === null) {
            notifier.danger('WCFC Member ID, first name, last name, start date, and instructor are required.');
        } else {
            const json = createStudentData();
            const response = await fetch('/api/student', {
                method: 'post',
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(json)
            });
            if (response.ok) {
                notifier.success('Student created.');
                clearStudent(true);
            } else {
                notifier.danger('Student creation failed.');
            }
        }
    }

	async function updateStudent() {
        // Validate that we have all the _required_ information
        if (wcfcId === null || fname === null || lname === null || startDate === null || instructor === null) {
            notifier.danger('WCFC Member ID, first name, last name, start date, and instructor are required.');
        } else {
            const json = createStudentData();
            const response = await fetch('/api/student', {
                method: 'put',
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(json)
            });
            if (response.ok) {
                notifier.success('Student updated.');
				dispatch('message', {
					value: wcfcId,
				});
                clearStudent(true);
            } else {
                notifier.danger('Student update failed.');
            }
        }
    }


    function createStudentData() {
        const data = {}

        if (wcfcId !== null) data['wcfcId'] = wcfcId;
        if (fname !== null) data['fname'] = fname;
        if (lname !== null)  data['lname'] = lname;
        if (startDate !== null)  data['startDate'] = startDate;
        if (startHours !== null)  data['startHours'] = startHours;
        if (soloDate !== null)  data['soloDate'] = soloDate;
        if (soloHours !== null)  data['soloHours'] = soloHours;
        if (certificateDate !== null)  data['certificateDate'] = certificateDate;
        if (certificateHours !== null)  data['certificateHours'] = certificateHours;
        if (active !== null)  data['active'] = active;
        if (exclude !== null) data['exclude'] = exclude;
        if (note !== null)  data['note'] = note;
        if (instructor !== null) data['instructor'] = instructor.id;

        return data;
    }

    async function uploadFlightRecord() {
        if (files == null || wcfcId == null || certificateDate == null) {
            notifier.danger("All values must be provided.")
        } else {
            const formData = new FormData();
            formData.append('wcfcId', wcfcId);
            formData.append('checkride', certificateDate);
            formData.append('file', files[0]);
            const response = await fetch('/api/upload', {
                method: 'post',
                body: formData
            });
            if (response.ok) {
                notifier.success('File uploaded successfully');
				dispatch('message', {
					value: wcfcId,
				});
            } else {
                notifier.danger('File failed to upload (not a CSV??)');
            }
            files = null;
			clearStudent(true);
        }
    }

	function clearStudent(clearId) {
		fname = null;
		lname = null;
		startDate = null;
		startHours = null;
		soloDate = null;
		soloHours = null;
		certificateDate = null;
		certificateHours = null;
		active = true;
		exclude = false;
		note = null;
        files = null;
		newstudent = true;
        if (clearId === true) wcfcId = null;
        instructor = null;
		studentLoaded = false;
	}

	function handleKeydown(e) {
		if (!e) e = window.event;
		var keyCode = e.code || e.key;
		if (keyCode == 'Enter' || keyCode == 'NumpadEnter' || keyCode == 'Tab') {
			loadStudent();
		}
	}

	function getFormattedDate(epoch, picker) {
		if (epoch === null) {
			return null;
		} else {
			var date = new Date(epoch);
			var year = date.getFullYear();

			var month = (1 + date.getMonth()).toString();
			month = month.length > 1 ? month : '0' + month;

			var day = date.getDate().toString();
			day = day.length > 1 ? day : '0' + day;

			if (picker == true) return year + '-' + month + '-' + day;
			else return month + '-' + day + '-' + year;
		}
	}

	function popup(classname, toggle) {
		var y = document.getElementsByClassName(classname);
		if (toggle) {
			// Turn on the display
			y[0].style.visibility = 'visible';
		} else {
			// Turn off the display
			y[0].style.visibility = 'hidden';
		}
	}

	function closeonescape(e) {
		if (!e) e = window.event;
		var keyCode = e.code || e.key;
		if (keyCode == 'Escape') {
			popup('uploadHelp', false);
		}
	}
</script>

<svelte:window on:keydown={(e) => closeonescape(e)} />

{#if $user && admin === true}
	<div class="member">
		WCFC Id : <input id=wcfcId bind:value={wcfcId} onkeydown={(e) => handleKeydown(e)} />
	</div>
{/if}

<div>
	<table>
		<tbody>
			{#if $user && admin === true}
				<tr><td>First Name :</td><td><input name="firstName" bind:value={fname} /></td></tr>
				<tr><td>Last Name :</td><td><input name="lastName" bind:value={lname} /></td></tr>
				<tr><td>Start Date :</td><td><input type="date" bind:value={startDate} /></td>
					<td>Start Hours :</td><td><input type="number" bind:value={startHours} /></td></tr>
			{:else}
				<tr><td>Name :</td><td>{fname} {lname}</td></tr>
				<tr><td>Start Date :</td><td>{startDate}</td>
					<td>Start Hours :</td><td>{startHours}</td></tr>
			{/if}
			<tr><td>Solo Date :</td><td><input type="date" bind:value={soloDate} /></td>
				<td>Solo Hours :</td><td><input type="number" bind:value={soloHours} /></td></tr>
			<tr><td>Checkride Date :</td><td><input type="date" bind:value={certificateDate} /></td>
				<td>Checkride Hours :</td><td><input type="number" bind:value={certificateHours} /></td></tr>

			{#if $user && admin === true}
				<tr><td colspan="4" class="heading">Administrative Use Only</td></tr>
				<tr>
					<td>Active student :</td><td><input type="checkbox" bind:checked={active} /></td>
					<td>Exclude from stats:</td><td><input type="checkbox" bind:checked={exclude} /></td>
                </tr>

                <tr><td class="note">Instructor : </td>
                    <td>
                        <select bind:value={instructor}>
                            {#each instructors as item}
                                <option value={item}>{item.name}</option>
                            {/each}
                        </select>
                    </td>
                </tr>

				<tr>
                    <td class="note">Note : </td>
                    <td colspan="3"><textarea bind:value={note} rows="4" cols="50"></textarea></td>
                </tr>
			{/if}
		</tbody>
	</table>
	{#if newstudent === true}
		<button disabled={wcfcId === null} onclick={() => {createStudent(); }}>
            Create New Student
        </button>
	{:else}
		<button onclick={() => {updateStudent();}}>
            Update Existing Student
        </button>
	{/if}
	<button onclick={() => {wcfcId = null;clearStudent(true);}}>
        Clear/cancel Student
    </button>

	{#if studentLoaded}
		{#if $user && admin === true}
			{#if uploaded === false}
				<div class="heading">Upload Flight History
					<span class="helper" onclick={() => {popup('uploadHelp', true)}}>
						<img src="/question.png" />
					</span>
				</div>

				<div class=filename>
					<input disabled={certificateDate === null} type="file" bind:files />
					{#if files && files.length > 0}
						{files[0].name}
					{/if}
				</div>
				<button disabled={files === null} onclick={() => {uploadFlightRecord()}}>
					Upload {fname} {lname} Flight History
				</button>
			{:else}
				<div class=uploaded>Student ({wcfcId}) flight record already uploaded.</div>
			{/if}
		{/if}
	{/if}
</div>

<div class="uploadHelp">
	<div class="close" onclick={() => {popup('uploadHelp', false)}}><img class=helper src="/close.png" /></div>
	<div class="helptitle">Flight Upload</div>
	<p>
		Once a student has completed their training we upload their flight history taken from
        MyFBO. The history is retrieved using the script entitled
        "<span class="title">dfrye - One Member's Flights</span>".
        Those results must be 'groomed' such that it has ONLY the desired member's flights included.
	</p>
	<p>
		The ability of MyFBO to generate the needed report is limited. The script allows you to only
		specify a range of last names. Therefore if there are people with the same last name (i.e.
		'Smith') you will have to weed out those records that are not for the student whose data you
		are wishing to upload. This is done by using a tool such as 'grep' on Linux to select
		ONLY those records which match the student in question. This can usually be accomplished by
        selecting the records with the appropriate first name.
	</p>
	<p>
		<i>However</i>, that has limits as we do have multiple members with the same first
		and last names. In that case find the MyFBO "customer number" for the desired student and
        use that to select only the records for the individual you are targeting.
	</p>
	<p>
		Yes, this is a pain. No, there is no better option. No, I don't know a tool you can use to
		select the right records on Windows. Go ask a Windows geek. :)
	</p>
</div>

<style>
	.uploaded {
		font-size: 1.2em;
		padding-top: 20px;
	}
	input[type='number'] {
		width: 5em;
	}
	button {
		margin-top: 20px;
	}
    .filename {
        font-size: 1.2em;
    }
	.title {
		font-weight: bold;
	}
	.heading {
		font-size: 1.2em;
		color: teal;
		padding-top: 2em;
		padding-bottom: 0.5em;
	}
	.member {
		margin-bottom: 20px;
	}
	.note {
		vertical-align: top;
	}
	.helper {
		color: black;
		margin-left: 10px;
        cursor: pointer;
	}
	.uploadHelp {
		visibility: hidden;
		position: fixed;
		width: 60%;
		height: auto;
		padding-bottom: 1em;
		left: 50%;
		top: 50%;
		transform: translate(-50%, -50%);
		border-radius: 25px;
		background: rgba(255, 255, 255, 1);
		border: 3px solid teal;
	}
	.uploadHelp p {
		margin-left: 30px;
		margin-right: 30px;
		margin-bottom: 5px;
	}
	.helptitle {
		text-align: center;
		text-decoration: underline;
		font-size: 2em;
		color: teal;
		padding-top: 2em;
		padding-bottom: 0.5em;
	}
	.close {
		float: right;
		margin: 20px;
	}

    [type="file"] {
        width: 110px;
        min-width: 10ch;
    }

    [type="file"]::file-selector-button {
        width: 100%;
        margin-inline-end: 0;
        padding: 0.6rem;
        background-color: rgba(0, 128, 128, 0.295);
        color: smoke;
        border: none;
        border-radius: 5px;
        text-transform: uppercase;
    }
</style>
