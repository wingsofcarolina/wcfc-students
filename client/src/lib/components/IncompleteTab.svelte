<script>
    import { onMount } from "svelte";
    import { goto } from "$app/navigation";
    import { user } from '$lib/store.js'
    import { notifier } from '@beyonk/svelte-notifications'
    import Students from '$lib/components/Students.svelte'
    import StudentInput from '$lib/components/StudentInput.svelte'

    let students = $state(null);
    let wcfcId = $state(null);

    // When this page is mounted set the global server
    // value, get a question, and then also get the
    // currently active user (or "Anonymous" if nobody
    // is logged in).
    onMount(async () => {
        if ( ! $user ) goto('/');
        loadIncomplete();
    });

    const loadIncomplete = async () => {
        students = null;
        const response = await fetch("/api/students/incomplete", {
            method: "get",
            withCredentials: true,
            headers: {
                Accept: "application/json",
            },
        });
        if (!response.ok) {
            if (response.status == 401) {
                console.log("User not authenticated, redirecting to login");
                goto("login");
            } else {
                notifier.danger("Retrieve of student list failed.");
            }
        } else {
            let reply = await response.json();
            students = reply.students;
			console.log('students : ', students);
        }
    };

    function handleMessage(event) {
        loadIncomplete();
        wcfcId = null;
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
			popup('popupHelp', false);
		}
	}     
</script>

<svelte:window on:keydown={(e) => closeonescape(e)} />

{#if wcfcId === null}
    <div class="presentation">
        {#if $user && students}
            <div class='instructor'>Incomplete Students</div>
            <span class="helper" onclick={() => {popup('popupHelp', true)}}>
                <img src="/question.png" />
            </span>
            <Students admin=true activeSwitch=false students={students} bind:wcfcId={wcfcId} />
        {/if}
    </div>
{:else}
    <StudentInput bind:wcfcId={wcfcId} on:message={handleMessage}/>
{/if}

<div class="popupHelp">
	<div class="close" onclick={() => {popup('popupHelp', false)}}><img class=helper src="/close.png" /></div>
	<div class="helptitle">Incomplete Student Page</div>
	<p>
		This page displays all students, for all instructors, whose state is considered to be in 
        some way, incomplete. Incomplete means a student is showing as 'active', they have a 
		certificate completion date, but have not had their flight record uploaded. Until the 
		flight record for the student is uploaded their information will be considered incomplete.
	</p>
	<p>
		The major reason is that they have finished their training, received their private pilot 
        certificate, but have not had their flight record updated. Only those with administrative
        access to this server can upload flight records.
	</p>
	<p>
		That flight record data must be taken from MyFBO, and must be "groomed" prior to being 
        uploaded into this server. This is a messy process, so consult with Dwight Frye prior 
        to attempting to retrieve, groom, and upload any flight data.
	</p>
	<p>
		<i>You have been warned. :) </i>
	</p>
</div>

<style>
    .instructor {
        display:inline-block;
        font-size: 2.0em;
        padding-bottom: 10px;
    }
	.helper {
		color: black;
		margin-left: 10px;
        cursor: pointer;
	}
	.popupHelp {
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
	.popupHelp p {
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
</style>
