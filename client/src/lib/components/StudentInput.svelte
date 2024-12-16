<script>
    import { onMount } from "svelte";
    import { user } from '$lib/store.js'
    import { notifier } from '@beyonk/svelte-notifications'

    let { memberId = $bindable() } = $props();

    let admin = $state(false);
    let newstudent = $state(true);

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
    
    onMount(async () => {
        console.log($user);
        admin = $user.admin;
        if ( memberId ) loadStudent();
    });

    async function loadStudent() {
        if (memberId) {
            const response = await fetch('/api/student/' + memberId, {
                withCredentials: true,
            });
            if (response.ok) {
                let student = await response.json();
                console.log('Student : ', student);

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
                newstudent = false;
            } else {
                notifier.info('Creating new student');
                clearStudent();
            }
        }
    }

    function createNew() {
        console.log('createNew()');
    }

    function updateExisting() {
        console.log('updateExisting()');
    }

    function clearStudent() {
        console.log('clearStudent()');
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
        newstudent = true;
    }

    function handleKeydown(e) {
        if (!e) e = window.event;
        var keyCode = e.code || e.key;
        if (keyCode == 'Enter' || keyCode == 'NumpadEnter') {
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
        
            if (picker == true)
                return year + '-' + month + '-' + day;
            else
                return month + '-' + day + '-' + year;
        }
    }
</script>

{#if $user && admin === true}
    <div class=member>
        Member Id : <input bind:value={memberId} onkeydown={e=>handleKeydown(e)} />
    </div>
{/if}

<div>
    <table>
        <tbody>
            {#if $user && admin === true}
                <tr><td>First Name :</td><td><input name="firstName" bind:value={fname}/></td></tr>
                <tr><td>Last Name :</td><td><input name="lastName" bind:value={lname}/></td></tr>
                <tr><td>Start Date :</td><td><input type="date" bind:value={startDate}/></td>
                    <td>Start Hours :</td><td><input type="number" bind:value={startHours} /></td></tr>
            {:else}
                <tr><td>Name :</td><td>{fname} {lname}</td></tr>
                <tr><td>Start Date :</td><td>{startDate}</td>
                    <td>Start Hours :</td><td>{startHours}</td></tr>
            {/if}
            <tr><td>Solo Date :</td><td><input type="date" bind:value={soloDate}/></td>
                <td>Solo Hours :</td><td><input type="number" bind:value={soloHours} /></td></tr>
            <tr><td>Checkride Date :</td><td><input type="date" bind:value={certificateDate}/></td>
                <td>Checkride Hours :</td><td><input type="number" bind:value={certificateHours} /></td></tr>

            {#if $user && admin === true}
                <tr><td colspan=4 class=heading>Administrative Use Only</td></tr>
                <tr><td>Active student :</td><td><input type=checkbox bind:value={active} bind:checked={active} /></td>
                    <td>Exclude from stats:</td><td><input type=checkbox bind:value={exclude} bind:checked={exclude} /></td></tr>
                <tr><td class=note>Note : </td><td colspan=3><textarea rows="4" cols="50"></textarea></td></tr>
            {/if}
        </tbody>
    </table>
    {#if newstudent === true}
        <button disabled={memberId === null} onclick={() => {memberId = null; createNew()}}>Create New Student</button>
    {:else}
        <button onclick={() => {memberId = null; updateExisting()}}>Update Existing Student</button>
    {/if}
    <button onclick={() => {memberId = null; clearStudent()}}>Clear/cancel Student</button>

    {#if $user && admin === true}
        <div class=heading>Upload Flight History</div>
        <p>If a student has completed their training, upload the flight history taken from MyFBO.
            The history is retrieved using the script entitled "dfrye - One Member's Flights". It
            must be 'groomed' such that it has ONLY the one member's flights included.
        </p>
        <button disabled={certificateDate === null}>
            Upload {fname} {lname} Flight History
        </button>
    {/if}
</div>

<style>
    input[type=number] {
        width: 5em;
    }
    button {
        margin-top: 20px;
    }
    .heading {
        font-size: 1.2em;
        color: lightskyblue;
        padding-top: 2.0em;
        padding-bottom: 0.5em;
    }
    .member {
        margin-bottom: 20px;
    }
    .note {
        vertical-align: top;
    }
</style>