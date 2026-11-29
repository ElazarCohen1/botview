import type {Review, ReviewFile} from "../../types/Review";
import {GitProviderEnum} from "../../types/Git";


export async function getReviews(
    provider: GitProviderEnum = GitProviderEnum.GITHUB
): Promise<Review[]> {
    const res = await fetch(`/api/reviews?provider=${encodeURIComponent(provider)}`);
    if (!res.ok) {
        throw new Error(`Impossible de récupérer les reviews : HTTP ${res.status}`);
    }

    return await res.json() as Review[];
}

export async function getReview(id: number): Promise<Review> {

    const res = await fetch(`/api/reviews/${encodeURIComponent(id)}`);
    if (!res.ok) {
        throw new Error(`Impossible de récupérer la review : HTTP ${res.status}`);
    }
    return await res.json() as Review;
}

export async function getReviewFiles(id: number): Promise<ReviewFile[]> {
    const res = await fetch(`/api/reviews/${encodeURIComponent(id)}/files`);
    if (!res.ok) {
        throw new Error(`Impossible de récupérer les fichiers : HTTP ${res.status}`);
    }
    return await res.json() as ReviewFile[];
}
