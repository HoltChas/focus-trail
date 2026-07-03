import "./index.css";
import { Composition } from "remotion";
import { FocusTrailPromo } from "./Composition";

export const RemotionRoot: React.FC = () => {
  return (
    <>
      <Composition
        id="FocusTrailPromo"
        component={FocusTrailPromo}
        durationInFrames={480}
        fps={30}
        width={1920}
        height={1080}
      />
    </>
  );
};
