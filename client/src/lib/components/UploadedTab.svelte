<script>
    import { onMount, tick } from "svelte";
    import { goto } from "$app/navigation";
    import { user } from '$lib/store.js'
    import { notifier } from '@beyonk/svelte-notifications'
	import VirtualList from 'svelte-tiny-virtual-list';

    let students = $state(null);
    // svelte-ignore non_reactive_update
    let instructorId = null;

    // When this page is mounted set the global server
    // value, get a question, and then also get the
    // currently active user (or "Anonymous" if nobody
    // is logged in).
    onMount(async () => {
        if ( ! $user ) goto('/');
        loadStudents();
    });

    const loadStudents = async () => {
        const response = await fetch("/api/students/uploaded", {
            method: "get",
            withCredentials: true,
            headers: {
                Accept: "application/json"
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
            students = await response.json();
        }
    };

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

<div class="presentation">
    <div class='instructor'>Uploaded Students</div>
    <span class="helper" onclick={() => {popup('popupHelp', true)}}>
        <img src="/question.png" />
    </span>

    {#if students}
        <!-- https://github.com/jonasgeiler/svelte-tiny-virtual-list -->
        <VirtualList width='100%' height={360} itemCount={students.length} itemSize={30}
            scrollToAlignment='start'>
            <div slot="item" let:index let:style {style}>
                {index} -- {students[index].wcfcId} : {students[index].firstName} {students[index].lastName}
                {#if students[index].exclude}<img class=warning src=/warning.png />{/if}
            </div>
        </VirtualList>
    {/if}
</div>

<div class="popupHelp">
	<div class="close" onclick={() => {popup('popupHelp', false)}}><img class=helper src="/close.png" /></div>
	<div class="helptitle">Uploaded Student Page</div>
	<p>
		This page displays all students for which flight data has been uploaded. These are 
        students that have completed their training and are those potentially included in 
        the calculation of the aggregate statistics.
	</p>
	<p>
		Any student may be excluded from the calculation of the aggregate statistics by 
        editing that student and selecting the "exclude" option. This can be done for those 
        students whose circumstance makes them an outlier and therefore undesirable. It 
        would take some extreme situation, I believe, for someone to need to be excluded.
        But the option is there.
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
    .warning {
        position: absolute;
        bottom: 10px;
        padding-left: 5px;
    }
</style>