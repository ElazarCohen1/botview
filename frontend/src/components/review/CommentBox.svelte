<script lang="ts">
    import type {LineComment} from "../../types/Review";

    let {comment}: { comment: LineComment } = $props();
</script>

<div class="alert alert-warning m-2 py-2" style="font-family: var(--bs-body-font-family)">
    <span class="badge text-bg-secondary me-2">{comment.humanFlag ? "Humain" : "IA"}</span>
    {comment.message}
</div>