<script>
    export let students;
    import Student from '$lib/components/Student.svelte'

    console.log('==> ', students);
</script>

<table>
    <tr><th></th><th colspan=2>Start</th><th colspan=2>Solo</th><th colspan=2>Checkride</th></tr>
    <tr><th>Name</th><th>Date</th><th>Hours</th><th>Date</th><th>Hours</th><th>Date</th><th>Hours</th></tr>
    {#each students as student}
        <Student student={student} />
    {/each}
</table>

<style>
    table, th {
    border: 1px solid;
    }    
    table {
        border-collapse: collapse;
        width: 80%;
    }
</style>